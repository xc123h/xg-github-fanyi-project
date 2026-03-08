package com.xg.auth.model.vo;

import com.xg.common.entity.model.entity.User;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息响应对象
 * 对应接口：GET /auth/me
 * 敏感字段已脱敏处理，不返回 githubAccessToken 等原始 Token
 */
@Data
public class UserVO {

    /**
     * 用户主键 ID（雪花算法）
     */
    private Long id;

    /**
     * GitHub 平台用户 ID
     */
    private Long githubId;

    /**
     * GitHub 用户名（登录名），如 octocat
     */
    private String username;

    /**
     * GitHub 用户头像地址
     */
    private String avatarUrl;

    /**
     * OpenRouter API Key（脱敏展示）
     * 仅返回前 12 位字符 + ***，如 sk-or-v1-xxxx***
     * 未配置时返回 null
     */
    private String openrouterApiKey;

    /**
     * 用户当前配置的默认 AI 模型 ID，如 openai/gpt-4o-mini
     */
    private String defaultModel;

    /**
     * 账号注册时间
     */
    private LocalDateTime createTime;

    /**
     * 将 User 实体转换为 UserVO，自动处理 apiKey 脱敏
     */
    public static UserVO of(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setGithubId(user.getGithubId());
        vo.setUsername(user.getUsername());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setDefaultModel(user.getDefaultModel());
        vo.setCreateTime(user.getCreateTime());

        String apiKey = user.getOpenrouterApiKey();
        if (apiKey != null && apiKey.length() > 12) {
            vo.setOpenrouterApiKey(apiKey.substring(0, 12) + "***");
        } else {
            vo.setOpenrouterApiKey(apiKey);
        }
        return vo;
    }
}
