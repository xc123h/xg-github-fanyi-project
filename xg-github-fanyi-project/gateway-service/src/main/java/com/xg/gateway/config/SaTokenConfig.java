package com.xg.gateway.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xg.common.core.common.ResultUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Sa-Token 网关统一鉴权配置
 *
 * 鉴权逻辑（按优先级）：
 *   1. 固定白名单（代码写死）：/auth/login、/auth/register 等无需登录的公开接口
 *   2. 动态白名单（Nacos 热更新）：sa-token.ignore.whites 配置项
 *   3. 其余所有请求：必须携带有效 satoken，否则返回 HTTP 401
 */
@Configuration
public class SaTokenConfig {

    private static final Logger log = LoggerFactory.getLogger(SaTokenConfig.class);

    /** 固定白名单：不受 Nacos 影响，始终放行 */
    private static final List<String> STATIC_WHITE_LIST = List.of(
            "/auth/login",
            "/auth/register",
            "/auth/github/callback",
            "/favicon.ico"
    );

    @Autowired
    private SecurityProperties securityProperties;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Bean
    public SaReactorFilter getSaReactorFilter() {
        return new SaReactorFilter()
                // 拦截所有路径
                .addInclude("/**")
                // 鉴权逻辑：每次请求进入时执行
                .setAuth(obj -> {
                    String path = SaHolder.getRequest().getRequestPath();
                    log.info("[Sa-Token] 收到请求 path={}", path);

                    // 合并固定白名单 + Nacos 动态白名单
                    List<String> allWhites = new ArrayList<>(STATIC_WHITE_LIST);
                    allWhites.addAll(securityProperties.getWhites());
                    log.info("[Sa-Token] 当前白名单={}", allWhites);

                    // 完全遵照官方文档模式：匹配所有路径，排除白名单，其余必须登录
                    SaRouter.match("/**")
                            .notMatch(allWhites)
                            .check(r -> {
                                log.info("[Sa-Token] 开始鉴权 path={}", path);
                                StpUtil.checkLogin();
                                log.info("[Sa-Token] 鉴权通过 path={} loginId={}", path, StpUtil.getLoginId());
                            });
                })
                // 异常处理：返回 JSON 格式的 401 错误
                .setError(e -> {
                    log.warn("[Sa-Token] 鉴权失败 message={}", e.getMessage());
                    // 设置 HTTP 状态码为 401
                    SaHolder.getResponse().setStatus(HttpStatus.UNAUTHORIZED.value());
                    try {
                        return objectMapper.writeValueAsString(ResultUtils.error(401, "未登录或 Token 已过期，请重新登录"));
                    } catch (Exception ex) {
                        return "{\"code\":401,\"message\":\"未登录或 Token 已过期，请重新登录\",\"data\":null}";
                    }
                });
    }
}
