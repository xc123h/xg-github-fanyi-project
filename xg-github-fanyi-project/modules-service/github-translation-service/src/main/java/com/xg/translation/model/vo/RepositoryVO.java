package com.xg.translation.model.vo;

import com.xg.common.entity.model.entity.Repository;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 仓库信息响应对象
 * 对应接口：POST /repo/import、GET /repo/list、GET /repo/{id}
 */
@Data
public class RepositoryVO {

    /**
     * 仓库主键 ID（雪花算法）
     */
    private Long id;

    /**
     * 仓库全名，格式为 owner/repo，如 octocat/my-project
     */
    private String repoFullName;

    /**
     * 仓库 GitHub 主页 URL，如 https://github.com/octocat/my-project
     */
    private String repoUrl;

    /**
     * 仓库描述，来自 GitHub，可为 null
     */
    private String description;

    /**
     * 基准（源）语言代码，如 zh-CN
     * 翻译时以该语言的文档作为原文
     */
    private String sourceLanguage;

    /**
     * 目标翻译语言列表，如 ["en","ja","ko"]
     * 为空时表示尚未配置，无法触发翻译任务
     */
    private List<String> targetLanguages;

    /**
     * 忽略的文件/目录路径列表，如 ["node_modules/","CHANGELOG.md"]
     * 为空时表示翻译所有 .md 文件
     */
    private List<String> ignorePaths;

    /**
     * 翻译使用的 AI 模型 ID，如 openai/gpt-4o-mini
     */
    private String aiModel;

    /**
     * 最后处理的 Git Commit SHA
     * 增量翻译时以此与最新 Commit 对比，找出变更文件
     * 首次导入时为 null
     */
    private String lastCommitSha;

    /**
     * 最后一次翻译完成时间
     * 首次导入或从未翻译时为 null
     */
    private LocalDateTime lastTranslateTime;

    /**
     * 仓库状态（0=正常，1=禁用）
     */
    private Integer status;

    /**
     * 仓库导入时间
     */
    private LocalDateTime createTime;

    /**
     * 将 Repository 实体转换为 RepositoryVO
     */
    public static RepositoryVO of(Repository repo) {
        RepositoryVO vo = new RepositoryVO();
        vo.setId(repo.getId());
        vo.setRepoFullName(repo.getRepoFullName());
        vo.setRepoUrl(repo.getRepoUrl());
        vo.setDescription(repo.getDescription());
        vo.setSourceLanguage(repo.getSourceLanguage());
        vo.setTargetLanguages(repo.getTargetLanguages());
        vo.setIgnorePaths(repo.getIgnorePaths());
        vo.setAiModel(repo.getAiModel());
        vo.setLastCommitSha(repo.getLastCommitSha());
        vo.setLastTranslateTime(repo.getLastTranslateTime());
        vo.setStatus(repo.getStatus());
        vo.setCreateTime(repo.getCreateTime());
        return vo;
    }
}
