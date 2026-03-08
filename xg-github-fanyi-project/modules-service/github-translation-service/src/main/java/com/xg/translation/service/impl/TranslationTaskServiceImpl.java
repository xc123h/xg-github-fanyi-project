package com.xg.translation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xg.common.core.common.ErrorCode;
import com.xg.common.core.exception.BusinessException;
import com.xg.common.core.page.PageResult;
import com.xg.common.entity.model.entity.Repository;
import com.xg.common.entity.model.entity.TranslationFile;
import com.xg.common.entity.model.entity.TranslationTask;
import com.xg.common.entity.model.entity.User;
import com.xg.translation.client.GithubApiClient;
import com.xg.translation.kafka.TranslationTaskProducer;
import com.xg.translation.mapper.TranslationTaskMapper;
import com.xg.translation.model.param.StartTaskParam;
import com.xg.translation.model.vo.FileTreeNodeVO;
import com.xg.translation.model.vo.TaskVO;
import com.xg.translation.service.RepositoryService;
import com.xg.translation.service.TranslationFileService;
import com.xg.translation.service.TranslationTaskService;
import com.xg.translation.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TranslationTaskServiceImpl extends ServiceImpl<TranslationTaskMapper, TranslationTask>
        implements TranslationTaskService {

    private final RepositoryService repositoryService;
    private final TranslationFileService fileService;
    private final UserService userService;
    private final GithubApiClient githubApiClient;
    private final TranslationTaskProducer producer;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long startTask(Long userId, StartTaskParam param) {
        Repository repo = repositoryService.getById(param.getRepoId());
        if (repo == null || !repo.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "仓库不存在或无权限");
        }
        if (repo.getTargetLanguages() == null || repo.getTargetLanguages().isEmpty()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "仓库未配置目标语言，请先完成配置");
        }

        User user = userService.getById(userId);
        if (user == null || user.getGithubAccessToken() == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "用户 GitHub Token 不存在");
        }

        String token = user.getGithubAccessToken();
        String[] ownerRepo = repo.getRepoFullName().split("/");
        String owner = ownerRepo[0];
        String repoName = ownerRepo[1];

        // 获取待翻译文件列表（全量取 .md 文件）
        List<FileTreeNodeVO> fileTree = githubApiClient.getFileTree(owner, repoName, token);
        List<String> filesToTranslate = fileTree.stream()
                .filter(f -> "file".equals(f.getType()))
                .map(FileTreeNodeVO::getPath)
                .collect(Collectors.toList());

        // 增量翻译：只取变更文件
        if (param.getTaskType() == 1 && repo.getLastCommitSha() != null) {
            try {
                Map<String, Object> repoInfo = githubApiClient.getRepoInfo(owner, repoName, token);
                String branch = (String) repoInfo.getOrDefault("default_branch", "main");
                String latestSha = githubApiClient.getLatestCommitSha(owner, repoName, branch, token);
                List<String> changed = githubApiClient.getChangedFiles(
                        owner, repoName, repo.getLastCommitSha(), latestSha, token);
                filesToTranslate = filesToTranslate.stream()
                        .filter(changed::contains)
                        .collect(Collectors.toList());
            } catch (Exception e) {
                log.warn("[Task] 增量变更检测失败，降级为全量翻译", e);
            }
        }

        List<String> targetLangs = repo.getTargetLanguages();
        int totalFiles = filesToTranslate.size() * targetLangs.size();

        // 创建翻译任务
        TranslationTask task = new TranslationTask();
        task.setUserId(userId);
        task.setRepoId(repo.getId());
        task.setTaskType(param.getTaskType());
        task.setStatus(0);
        task.setTotalFiles(totalFiles);
        task.setTranslatedFiles(0);
        task.setTargetLanguages(targetLangs);
        this.save(task);

        // 创建文件明细记录
        List<TranslationFile> fileRecords = new ArrayList<>();
        for (String filePath : filesToTranslate) {
            for (String lang : targetLangs) {
                TranslationFile tf = new TranslationFile();
                tf.setTaskId(task.getId());
                tf.setRepoId(repo.getId());
                tf.setFilePath(filePath);
                tf.setTargetLanguage(lang);
                tf.setStatus(0);
                fileRecords.add(tf);
            }
        }
        fileService.saveBatch(fileRecords);

        // 投递 Kafka
        producer.sendTask(task.getId());

        log.info("[Task] 翻译任务创建成功 taskId={} totalFiles={}", task.getId(), totalFiles);
        return task.getId();
    }

    @Override
    public TaskVO getTaskVO(Long userId, Long taskId) {
        TranslationTask task = this.getById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "任务不存在");
        }
        if (!task.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限查看该任务");
        }
        TaskVO vo = TaskVO.of(task);
        // 填充仓库名
        Repository repo = repositoryService.getById(task.getRepoId());
        if (repo != null) {
            vo.setRepoFullName(repo.getRepoFullName());
        }
        return vo;
    }

    @Override
    public PageResult<TaskVO> listTasks(Long userId, Long repoId, int current, int pageSize) {
        Page<TranslationTask> page = this.page(
                new Page<>(current, pageSize),
                new LambdaQueryWrapper<TranslationTask>()
                        .eq(TranslationTask::getUserId, userId)
                        .eq(repoId != null, TranslationTask::getRepoId, repoId)
                        .orderByDesc(TranslationTask::getCreateTime));

        List<TaskVO> list = page.getRecords().stream()
                .map(TaskVO::of)
                .collect(Collectors.toList());

        return PageResult.of(page.getTotal(), list);
    }
}
