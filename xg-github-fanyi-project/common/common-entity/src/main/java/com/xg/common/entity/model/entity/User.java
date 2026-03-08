package com.xg.common.entity.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表
 * 存储通过 GitHub OAuth 登录的用户信息
 */
@TableName(value = "user")
@Data
public class User {

    /**
     * 主键 ID（雪花算法，分布式唯一，由 MyBatisPlus 自动生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * GitHub 平台用户 ID（全局唯一，作为用户识别的唯一凭证）
     */
    private Long githubId;

    /**
     * GitHub 用户名（登录名，如 octocat）
     */
    private String username;

    /**
     * GitHub 用户头像地址
     */
    private String avatarUrl;

    /**
     * GitHub OAuth Access Token，用于调用 GitHub API
     * 存储时应加密，查询后明文使用
     */
    private String githubAccessToken;

    /**
     * 用户自带的 OpenRouter API Key
     * 存储时应加密；为空时使用平台默认 Key
     */
    private String openrouterApiKey;

    /**
     * 用户默认使用的 AI 模型 ID，如 openai/gpt-4o-mini
     * 未配置时使用平台默认模型
     */
    private String defaultModel;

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
