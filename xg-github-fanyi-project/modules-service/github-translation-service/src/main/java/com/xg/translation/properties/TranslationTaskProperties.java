package com.xg.translation.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 翻译任务调度配置
 *
 * <p>对应 Nacos 配置前缀：{@code translation.task}
 * <p>所有字段均支持 Nacos 动态热更新，无需重启服务。
 */
@Data
@Component
@ConfigurationProperties(prefix = "translation.task")
public class TranslationTaskProperties {

    /** 失败后最大重试次数 */
    private int retryMax = 3;

    /** 重试间隔（毫秒） */
    private long retryDelayMs = 1000;

    /** 单次翻译批处理的最大文件数量 */
    private int batchSize = 10;

    /** SSE 连接超时时间（毫秒），默认 5 分钟 */
    private long sseTimeoutMs = 300_000;

    /** Kafka 消费的翻译任务 Topic 名称 */
    private String kafkaTopic = "translation.task.created";
}
