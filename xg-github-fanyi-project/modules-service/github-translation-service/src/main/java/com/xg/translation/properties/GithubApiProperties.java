package com.xg.translation.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * GitHub API 配置
 *
 * <p>对应 Nacos 配置前缀：{@code github}
 * <p>所有字段均支持 Nacos 动态热更新，无需重启服务。
 */
@Data
@Component
@ConfigurationProperties(prefix = "github")
public class GithubApiProperties {

    /** GitHub API 基础地址 */
    private String apiBaseUrl = "https://api.github.com";

    /** HTTP 请求超时时间（秒） */
    private int timeout = 30;

    /** 提交文件时的默认 Committer 名称 */
    private String committerName = "xg-bot";

    /** 提交文件时的默认 Committer 邮箱 */
    private String committerEmail = "bot@xg.com";
}
