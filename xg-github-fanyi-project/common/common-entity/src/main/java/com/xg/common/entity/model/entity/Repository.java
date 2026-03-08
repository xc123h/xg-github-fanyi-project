package com.xg.common.entity.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 已导入仓库表
 * 记录用户导入的 GitHub 仓库及其翻译配置
 */
@TableName(value = "repository", autoResultMap = true)
@Data
public class Repository {

    /**
     * 主键 ID（雪花算法，分布式唯一，由 MyBatisPlus 自动生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 所属用户 ID，关联 user 表
     */
    private Long userId;

    /**
     * GitHub 平台仓库 ID（同一用户下唯一，防止重复导入）
     */
    private Long githubRepoId;

    /**
     * 仓库短名称，如 my-project
     */
    private String repoName;

    /**
     * 仓库全名，格式为 owner/repo，如 octocat/my-project
     */
    private String repoFullName;

    /**
     * 仓库 GitHub 主页 URL，如 https://github.com/octocat/my-project
     */
    private String repoUrl;

    /**
     * 仓库描述，从 GitHub API 获取，可为空
     */
    private String description;

    /**
     * 基准（源）语言代码，默认 zh-CN
     * 翻译时以该语言文档为原文进行翻译
     */
    private String sourceLanguage;

    /**
     * 目标翻译语言列表，JSON 数组存储，如 ["en","ja","ko"]
     * 使用 JacksonTypeHandler 自动序列化/反序列化
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> targetLanguages;

    /**
     * 忽略的文件/目录路径列表，JSON 数组存储，如 ["node_modules/","CHANGELOG.md"]
     * 使用 JacksonTypeHandler 自动序列化/反序列化
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> ignorePaths;

    /**
     * 翻译任务使用的 AI 模型 ID，如 openai/gpt-4o-mini
     * 未配置时使用用户默认模型
     */
    private String aiModel;

    /**
     * 最后处理的 Git Commit SHA
     * 用于增量翻译时与最新 Commit 对比，找出变更文件
     */
    private String lastCommitSha;

    /**
     * 最后一次翻译完成时间
     */
    private LocalDateTime lastTranslateTime;

    /**
     * 仓库状态（0=正常，1=禁用）
     */
    private Integer status;

    /**
     * 记录创建时间，由 MyBatisPlus 自动填充（INSERT 时赋值）
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 记录最后更新时间，由 MyBatisPlus 自动填充（INSERT 和 UPDATE 时赋值）
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标志（0=未删除，1=已删除）
     * MyBatisPlus 查询时自动过滤已删除数据
     */
    @TableLogic
    private Integer isDeleted;
}
