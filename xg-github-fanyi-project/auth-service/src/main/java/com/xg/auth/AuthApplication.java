package com.xg.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 认证服务启动类
 *
 * <p>职责：
 * <ul>
 *   <li>处理 GitHub App OAuth 授权回调，完成用户注册/登录</li>
 *   <li>使用 Sa-Token 维护登录态（Session 存储在 Redis，与网关共享）</li>
 *   <li>对内暴露 /internal/users/** 接口，供 repo-service、translation-service 获取用户信息和凭证</li>
 * </ul>
 *
 * <p>端口：8081
 */
@SpringBootApplication(scanBasePackages = "com.xg")
@EnableDiscoveryClient
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
