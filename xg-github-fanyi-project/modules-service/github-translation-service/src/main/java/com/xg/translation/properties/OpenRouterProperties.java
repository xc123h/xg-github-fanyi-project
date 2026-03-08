package com.xg.translation.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * OpenRouter AI 接口配置
 *
 * <p>对应 Nacos 配置前缀：{@code openrouter}
 * <p>所有字段均支持 Nacos 动态热更新，无需重启服务。
 */
@Data
@Component
@ConfigurationProperties(prefix = "openrouter")
public class OpenRouterProperties {

    /** API 基础地址，例如 https://openrouter.ai/api/v1 */
    private String baseUrl;

    /** OpenRouter API Key */
    private String apiKey;

    /** 默认使用的 AI 模型，例如 openai/gpt-4o-mini */
    private String defaultModel;

    /** HTTP 请求超时时间（秒） */
    private int timeout = 60;

    /** 最大 token 数量限制 */
    private int maxTokens = 4096;
}
