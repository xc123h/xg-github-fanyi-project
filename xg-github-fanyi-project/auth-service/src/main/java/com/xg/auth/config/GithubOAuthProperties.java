package com.xg.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * GitHub OAuth 配置
 * 对应 Nacos auth-service-dev.yml 中 github.oauth.* 配置项
 * <p>
 * 示例 Nacos 配置：
 * github:
 * oauth:
 * client-id: your_client_id
 * client-secret: your_client_secret
 * redirect-uri: http://localhost:8080/auth/github/callback
 * frontend-callback: http://localhost:5173/oauth/callback
 */
@Data
@Component
@ConfigurationProperties(prefix = "github.oauth")
public class GithubOAuthProperties {

    private String clientId;

    private String clientSecret;

    /**
     * 回调地址，需与 GitHub App 配置完全一致
     */
    private String redirectUri;

    /**
     * OAuth 完成后重定向的前端页面地址
     */
    private String frontendCallback = "http://localhost:5173/oauth/callback";
}
