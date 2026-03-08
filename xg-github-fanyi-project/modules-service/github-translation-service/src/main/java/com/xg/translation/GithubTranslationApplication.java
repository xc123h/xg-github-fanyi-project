package com.xg.translation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 翻译调度服务启动类
 *
 * <p>职责：
 * <ul>
 *   <li>消费 Kafka 翻译任务消息（translation.task.created 等 Topic）</li>
 *   <li>调用 auth-feign-api 获取用户 GitHub Token 和 OpenRouter Key</li>
 *   <li>调用 repo-feign-api 获取仓库翻译配置</li>
 *   <li>调用 OpenRouter 完成 AI 翻译</li>
 *   <li>通过 GitHub API 将翻译结果提交到目标分支</li>
 *   <li>通过 SSE 推送实时任务进度给前端</li>
 * </ul>
 *
 * <p>端口：8084
 */
@SpringBootApplication(scanBasePackages = "com.xg")
@EnableDiscoveryClient
@ConfigurationPropertiesScan("com.xg.translation.properties")
public class GithubTranslationApplication {

    public static void main(String[] args) {
        SpringApplication.run(GithubTranslationApplication.class, args);
    }
}
