package com.xg.translation.kafka;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.xg.common.entity.model.entity.Repository;
import com.xg.common.entity.model.entity.TranslationFile;
import com.xg.common.entity.model.entity.TranslationTask;
import com.xg.common.entity.model.entity.User;
import com.xg.translation.client.GithubApiClient;
import com.xg.translation.client.OpenRouterClient;
import com.xg.translation.model.vo.SseProgressVO;
import com.xg.translation.service.RepositoryService;
import com.xg.translation.service.TranslationFileService;
import com.xg.translation.service.TranslationTaskService;
import com.xg.translation.service.UserService;
import com.xg.translation.sse.SseEmitterManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class TranslationTaskConsumer {

    private final TranslationTaskService taskService;
    private final TranslationFileService fileService;
    private final RepositoryService repositoryService;
    private final UserService userService;
    private final GithubApiClient githubApiClient;
    private final OpenRouterClient openRouterClient;
    private final SseEmitterManager sseEmitterManager;

    @KafkaListener(topics = "translation.task.created", groupId = "translation-group")
    public void onTaskCreated(ConsumerRecord<String, String> record) {
        Long taskId = Long.parseLong(record.value());
        log.info("[Kafka] 消费翻译任务 taskId={}", taskId);

        TranslationTask task = taskService.getById(taskId);
        if (task == null) {
            log.error("[Kafka] 任务不存在 taskId={}", taskId);
            return;
        }

        // 标记任务为执行中
        taskService.update(new LambdaUpdateWrapper<TranslationTask>()
                .eq(TranslationTask::getId, taskId)
                .set(TranslationTask::getStatus, 1)
                .set(TranslationTask::getStartedAt, LocalDateTime.now()));

        Repository repo = repositoryService.getById(task.getRepoId());
        User user = userService.getById(task.getUserId());

        if (repo == null || user == null) {
            failTask(taskId, "仓库或用户信息不存在");
            return;
        }

        String token = user.getGithubAccessToken();
        String apiKey = user.getOpenrouterApiKey();
        String model = repo.getAiModel();

        // 获取待翻译文件列表
        List<TranslationFile> files = fileService.list(new LambdaQueryWrapper<TranslationFile>()
                .eq(TranslationFile::getTaskId, taskId)
                .eq(TranslationFile::getStatus, 0));

        String[] ownerRepo = parseOwnerRepo(repo.getRepoFullName());
        String owner = ownerRepo[0];
        String repoName = ownerRepo[1];

        int total = files.size();
        int done = 0;

        for (TranslationFile file : files) {
            // 标记文件为翻译中
            updateFileStatus(file.getId(), 1, null);

            try {
                // 获取源文件内容
                String sourceContent = githubApiClient.getFileContent(
                        owner, repoName, file.getFilePath(), token);

                // 调用 OpenRouter 翻译
                String translated = openRouterClient.translate(
                        sourceContent, file.getTargetLanguage(), apiKey, model);

                // 提交翻译结果到 GitHub
                String targetPath = "translations/" + file.getTargetLanguage() + "/" + file.getFilePath();
                String commitMsg = "chore: add " + file.getTargetLanguage() + " translation for " + file.getFilePath();
                githubApiClient.createOrUpdateFile(owner, repoName, targetPath, translated, commitMsg, token);

                updateFileStatus(file.getId(), 2, null);
                done++;

                // 更新任务进度
                int progress = (int) ((done * 90.0) / total);
                taskService.update(new LambdaUpdateWrapper<TranslationTask>()
                        .eq(TranslationTask::getId, taskId)
                        .set(TranslationTask::getTranslatedFiles, done));

                sseEmitterManager.sendProgress(taskId,
                        SseProgressVO.translating(file.getFilePath(), file.getTargetLanguage(), progress));

            } catch (Exception e) {
                log.error("[Translation] 文件翻译失败 file={} lang={}", file.getFilePath(), file.getTargetLanguage(), e);
                updateFileStatus(file.getId(), 3, e.getMessage());
                sseEmitterManager.sendProgress(taskId,
                        SseProgressVO.error(file.getFilePath(), file.getTargetLanguage(), e.getMessage()));
            }
        }

        // 提交阶段
        sseEmitterManager.sendProgress(taskId, SseProgressVO.committing());

        // 更新仓库最新 Commit SHA
        try {
            Map<String, Object> repoInfo = githubApiClient.getRepoInfo(owner, repoName, token);
            String defaultBranch = (String) repoInfo.getOrDefault("default_branch", "main");
            String latestSha = githubApiClient.getLatestCommitSha(owner, repoName, defaultBranch, token);
            repositoryService.update(new LambdaUpdateWrapper<Repository>()
                    .eq(Repository::getId, repo.getId())
                    .set(Repository::getLastCommitSha, latestSha)
                    .set(Repository::getLastTranslateTime, LocalDateTime.now()));
        } catch (Exception e) {
            log.warn("[Translation] 更新 lastCommitSha 失败", e);
        }

        // 标记任务完成
        taskService.update(new LambdaUpdateWrapper<TranslationTask>()
                .eq(TranslationTask::getId, taskId)
                .set(TranslationTask::getStatus, 2)
                .set(TranslationTask::getTranslatedFiles, done)
                .set(TranslationTask::getFinishedAt, LocalDateTime.now()));

        sseEmitterManager.sendProgress(taskId, SseProgressVO.done());
        sseEmitterManager.complete(taskId);

        log.info("[Translation] 任务完成 taskId={} done={}/{}", taskId, done, total);
    }

    private void failTask(Long taskId, String reason) {
        taskService.update(new LambdaUpdateWrapper<TranslationTask>()
                .eq(TranslationTask::getId, taskId)
                .set(TranslationTask::getStatus, 3)
                .set(TranslationTask::getErrorMessage, reason)
                .set(TranslationTask::getFinishedAt, LocalDateTime.now()));
        sseEmitterManager.sendProgress(taskId, SseProgressVO.error(null, null, reason));
        sseEmitterManager.complete(taskId);
    }

    private void updateFileStatus(Long fileId, int status, String errorMsg) {
        fileService.update(new LambdaUpdateWrapper<TranslationFile>()
                .eq(TranslationFile::getId, fileId)
                .set(TranslationFile::getStatus, status)
                .set(TranslationFile::getErrorMessage, errorMsg));
    }

    private String[] parseOwnerRepo(String repoFullName) {
        String[] parts = repoFullName.split("/");
        if (parts.length != 2) {
            throw new IllegalArgumentException("无效的仓库全名: " + repoFullName);
        }
        return parts;
    }
}
