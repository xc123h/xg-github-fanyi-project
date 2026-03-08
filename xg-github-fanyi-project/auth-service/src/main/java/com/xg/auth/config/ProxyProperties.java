package com.xg.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * HTTP 代理配置
 * 对应 Nacos auth-service-dev.yml 中 proxy.* 配置项
 *
 * 示例 Nacos 配置：
 * proxy:
 *   enabled: true
 *   host: 127.0.0.1
 *   port: 7890
 */
@Data
@Component
@ConfigurationProperties(prefix = "proxy")
public class ProxyProperties {

    /** 是否启用代理，默认关闭 */
    private boolean enabled = false;

    /** 代理服务器地址，如 127.0.0.1 */
    private String host = "127.0.0.1";

    /** 代理服务器端口，如 Clash 默认 7890 */
    private int port = 7890;
}
