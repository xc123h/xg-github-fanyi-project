package com.xg.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 安全白名单配置
 * 绑定 Nacos 配置中心中的 sa-token.ignore 配置节，
 * Nacos 推送后自动刷新，无需重启服务
 */
@Component
@RefreshScope
@ConfigurationProperties(prefix = "sa-token.ignore")
public class SecurityProperties {

    /**
     * 不需要登录验证的路径白名单
     * 对应 Nacos 配置中的 sa-token.ignore.whites
     */
    private List<String> whites = new ArrayList<>();

    public List<String> getWhites() {
        return whites;
    }

    public void setWhites(List<String> whites) {
        this.whites = whites;
    }
}
