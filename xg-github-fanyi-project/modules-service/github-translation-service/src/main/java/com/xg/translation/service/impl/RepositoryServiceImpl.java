package com.xg.translation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xg.common.core.common.ErrorCode;
import com.xg.common.core.exception.BusinessException;
import com.xg.common.core.page.PageResult;
import com.xg.common.entity.model.entity.Repository;
import com.xg.common.entity.model.entity.User;
import com.xg.translation.client.GithubApiClient;
import com.xg.translation.mapper.RepositoryMapper;
import com.xg.translation.model.param.ImportRepoParam;
import com.xg.translation.model.param.UpdateRepoConfigParam;
import com.xg.translation.model.vo.FileTreeNodeVO;
import com.xg.translation.model.vo.RepositoryVO;
import com.xg.translation.service.RepositoryService;
import com.xg.translation.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RepositoryServiceImpl extends ServiceImpl<RepositoryMapper, Repository>
        implements RepositoryService {

    private final UserService userService;
    private final GithubApiClient githubApiClient;

    @Override
    public RepositoryVO importRepo(Long userId, ImportRepoParam param) {
        String repoUrl = param.getRepoUrl();
        if (!StringUtils.hasText(repoUrl)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "仓库 URL 不能为空");
        }

        String[] ownerRepo = parseRepoUrl(repoUrl);
        String owner = ownerRepo[0];
        String repoName = ownerRepo[1];
        String repoFullName = owner + "/" + repoName;

        // 校验是否已导入
        long count = this.count(new LambdaQueryWrapper<Repository>()
                .eq(Repository::getUserId, userId)
                .eq(Repository::getRepoFullName, repoFullName));
        if (count > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "仓库已导入，请勿重复添加");
        }

        // 获取用户 GitHub Token
        User user = userService.getById(userId);
        if (user == null || !StringUtils.hasText(user.getGithubAccessToken())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "用户 GitHub Token 不存在，请重新登录");
        }

        // 调用 GitHub API 获取仓库信息
        Map<String, Object> repoInfo;
        try {
            repoInfo = githubApiClient.getRepoInfo(owner, repoName, user.getGithubAccessToken());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "仓库不存在或无访问权限");
        }

        Long githubRepoId = Long.valueOf(repoInfo.get("id").toString());
        String description = (String) repoInfo.get("description");

        Repository repo = new Repository();
        repo.setUserId(userId);
        repo.setGithubRepoId(githubRepoId);
        repo.setRepoName(repoName);
        repo.setRepoFullName(repoFullName);
        repo.setRepoUrl(repoUrl);
        repo.setDescription(description);
        repo.setSourceLanguage("zh-CN");
        repo.setAiModel("openai/gpt-4o-mini");
        repo.setStatus(0);

        this.save(repo);
        return RepositoryVO.of(repo);
    }

    @Override
    public PageResult<RepositoryVO> listRepos(Long userId, int current, int pageSize) {
        Page<Repository> page = this.page(
                new Page<>(current, pageSize),
                new LambdaQueryWrapper<Repository>()
                        .eq(Repository::getUserId, userId)
                        .orderByDesc(Repository::getCreateTime));

        List<RepositoryVO> list = page.getRecords().stream()
                .map(RepositoryVO::of)
                .collect(Collectors.toList());

        return PageResult.of(page.getTotal(), list);
    }

    @Override
    public RepositoryVO getRepoVO(Long userId, Long repoId) {
        Repository repo = getAndCheckOwner(userId, repoId);
        return RepositoryVO.of(repo);
    }

    @Override
    public void updateConfig(Long userId, Long repoId, UpdateRepoConfigParam param) {
        Repository repo = getAndCheckOwner(userId, repoId);

        if (StringUtils.hasText(param.getSourceLanguage())) {
            repo.setSourceLanguage(param.getSourceLanguage());
        }
        if (param.getTargetLanguages() != null) {
            repo.setTargetLanguages(param.getTargetLanguages());
        }
        if (param.getIgnorePaths() != null) {
            repo.setIgnorePaths(param.getIgnorePaths());
        }
        if (StringUtils.hasText(param.getAiModel())) {
            repo.setAiModel(param.getAiModel());
        }

        this.updateById(repo);
    }

    @Override
    public List<FileTreeNodeVO> getFileTree(Long userId, Long repoId) {
        Repository repo = getAndCheckOwner(userId, repoId);
        User user = userService.getById(userId);
        if (user == null || !StringUtils.hasText(user.getGithubAccessToken())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "GitHub Token 不存在");
        }

        String[] ownerRepo = parseOwnerRepo(repo.getRepoFullName());
        return githubApiClient.getFileTree(ownerRepo[0], ownerRepo[1], user.getGithubAccessToken());
    }

    @Override
    public void deleteRepo(Long userId, Long repoId) {
        getAndCheckOwner(userId, repoId);
        this.removeById(repoId);
    }

    // ==================== 私有工具方法 ====================

    private Repository getAndCheckOwner(Long userId, Long repoId) {
        Repository repo = this.getById(repoId);
        if (repo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "仓库不存在");
        }
        if (!repo.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限操作该仓库");
        }
        return repo;
    }

    /** 解析 GitHub URL，返回 [owner, repo] */
    private String[] parseRepoUrl(String repoUrl) {
        String clean = repoUrl.trim().replaceAll("/$", "");
        // 处理 https://github.com/owner/repo 格式
        if (clean.contains("github.com/")) {
            String path = clean.substring(clean.indexOf("github.com/") + "github.com/".length());
            String[] parts = path.split("/");
            if (parts.length >= 2) {
                return new String[]{parts[0], parts[1]};
            }
        }
        throw new BusinessException(ErrorCode.PARAMS_ERROR, "无效的 GitHub 仓库 URL");
    }

    private String[] parseOwnerRepo(String repoFullName) {
        String[] parts = repoFullName.split("/");
        if (parts.length != 2) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "无效的仓库全名: " + repoFullName);
        }
        return parts;
    }
}
