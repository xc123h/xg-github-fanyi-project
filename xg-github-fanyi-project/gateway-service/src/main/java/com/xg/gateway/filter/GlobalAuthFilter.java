package com.xg.gateway.filter;

import cn.dev33.satoken.stp.StpUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 全局用户信息透传过滤器
 * 从 Token 中解析当前登录用户 ID，以请求头 X-User-Id 的形式透传给下游服务
 * 下游服务直接读取 X-User-Id 获取用户身份，无需重复验证 Token
 */
@Component
public class GlobalAuthFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 动态获取 Token 名称
        String tokenName = StpUtil.getTokenName();

        // 从请求头或 Cookie 中获取 Token
        String token = exchange.getRequest().getHeaders().getFirst(tokenName);
        if (token == null) {
            HttpCookie cookie = exchange.getRequest().getCookies().getFirst(tokenName);
            if (cookie != null) {
                token = cookie.getValue();
            }
        }

        if (token != null) {
            try {
                // 通过 Token 从 Redis 中获取登录用户 ID（不依赖响应式上下文）
                Object loginId = StpUtil.getLoginIdByToken(token);
                if (loginId != null) {
                    ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                            .header("X-User-Id", loginId.toString())
                            .build();
                    return chain.filter(exchange.mutate().request(mutatedRequest).build());
                }
            } catch (Exception ignored) {
                // Token 无效时不阻断请求（已由 SaReactorFilter 处理鉴权）
            }
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        // 在 SaReactorFilter 之后执行（SaReactorFilter order = -101）
        return 1;
    }
}
