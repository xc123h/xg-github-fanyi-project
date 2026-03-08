package com.xg.translation.controller;

import cn.dev33.satoken.stp.StpUtil;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestParam;
import com.xg.common.core.common.BaseResponse;
import com.xg.common.core.common.ResultUtils;
import com.xg.translation.properties.GithubApiProperties;
import com.xg.translation.properties.OpenRouterProperties;
import com.xg.translation.properties.TranslationTaskProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 测试接口（验证服务启动、配置热更新、日志过滤器）
 */
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestController {

    @Resource
    private OpenRouterProperties openRouterProperties;

    @Resource
    private GithubApiProperties githubApiProperties;

    @Resource
    private TranslationTaskProperties taskProperties;

    /**
     * 开发专用：模拟登录并返回 token（仅开发环境使用，生产环境需删除）
     * GET /test/dev-token?userId=1
     */
    @GetMapping("/dev-token")
    public BaseResponse<String> devToken(@RequestParam(defaultValue = "1") Long userId) {
        StpUtil.login(userId);
        return ResultUtils.success(StpUtil.getTokenValue());
    }

    /**
     * 健康检查
     * GET /test/ping
     */
    @GetMapping("/ping")
    public BaseResponse<String> ping() {
        return ResultUtils.success("github-translation-service is running!");
    }

    /**
     * 查看当前生效的 Nacos 配置（用于验证配置热更新是否生效）
     * GET /test/config
     */
    @GetMapping("/config")
    public BaseResponse<Map<String, Object>> config() {
        Map<String, Object> result = new LinkedHashMap<>();

        Map<String, Object> openRouter = new LinkedHashMap<>();
        openRouter.put("baseUrl", openRouterProperties.getBaseUrl());
        openRouter.put("defaultModel", openRouterProperties.getDefaultModel());
        openRouter.put("timeout", openRouterProperties.getTimeout());
        openRouter.put("maxTokens", openRouterProperties.getMaxTokens());
        result.put("openrouter", openRouter);

        Map<String, Object> github = new LinkedHashMap<>();
        github.put("apiBaseUrl", githubApiProperties.getApiBaseUrl());
        github.put("timeout", githubApiProperties.getTimeout());
        github.put("committerName", githubApiProperties.getCommitterName());
        github.put("committerEmail", githubApiProperties.getCommitterEmail());
        result.put("github", github);

        Map<String, Object> task = new LinkedHashMap<>();
        task.put("retryMax", taskProperties.getRetryMax());
        task.put("retryDelayMs", taskProperties.getRetryDelayMs());
        task.put("batchSize", taskProperties.getBatchSize());
        task.put("sseTimeoutMs", taskProperties.getSseTimeoutMs());
        task.put("kafkaTopic", taskProperties.getKafkaTopic());
        result.put("translationTask", task);

        return ResultUtils.success(result);
    }
}
