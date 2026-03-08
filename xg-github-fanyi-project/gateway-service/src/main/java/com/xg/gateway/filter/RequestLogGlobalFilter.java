package com.xg.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 请求日志过滤器 - 记录所有接口调用
 */
@Component
public class RequestLogGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(RequestLogGlobalFilter.class);

    public static final String REQ_HEADERS_MAP_ATTR = "debug.requestHeadersMap";

    // 从 Environment 获取当前激活的配置文件
    private final Environment environment;

    public RequestLogGlobalFilter(Environment environment) {
        this.environment = environment;
    }

    /** 不需要打印日志的路径前缀 */
    private static final Set<String> SKIP_PREFIXES = Set.of(
            "/actuator",
            "/favicon.ico"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        final String path = request.getURI().getRawPath();
        if (shouldSkip(path)) {
            return chain.filter(exchange);
        }

        String method = request.getMethod().name();
        String query = request.getURI().getRawQuery();
        String fullPath = (query != null && !query.isEmpty()) ? path + "?" + query : path;
        String remoteAddr = getRemoteAddr(request);

        long startTime = System.currentTimeMillis();

        log.info("========== 接口调用 ==========");
        log.info("请求方法: {}", method);
        log.info("请求路径: {}", fullPath);
        log.info("客户端IP: {}", remoteAddr);

        // 仅在 dev 环境收集请求头，放入 exchange attribute，并输出到控制台便于调试查看
        if (isDevProfile()) {
            Map<String, Object> requestHeadersMap = buildRequestHeadersMap(request);
            exchange.getAttributes().put(REQ_HEADERS_MAP_ATTR, requestHeadersMap);
            log.info("请求头Map: {}", requestHeadersMap);
        }

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long duration = System.currentTimeMillis() - startTime;
            log.info("请求耗时: {} ms", duration);
            log.info("============================");
        }));
    }

    /**
     * 判断是否需要跳过打印日志
     */
    private boolean shouldSkip(String path) {
        return SKIP_PREFIXES.stream().anyMatch(path::startsWith);
    }

    /**
     * 仅在 dev 环境打印全量请求头，避免生产环境日志泄露敏感信息
     */
    private boolean isDevProfile() {
        return environment.acceptsProfiles(Profiles.of("dev"));
    }

    /**
     * 将请求头转换为 HashMap，单值头取 String，多值头保留为 List<String>
     */
    private Map<String, Object> buildRequestHeadersMap(ServerHttpRequest request) {
        Map<String, Object> headerMap = new HashMap<>();
        request.getHeaders().forEach((name, values) -> {
            if (values == null || values.isEmpty()) {
                headerMap.put(name, "");
            } else if (values.size() == 1) {
                headerMap.put(name, values.get(0));
            } else {
                headerMap.put(name, List.copyOf(values));
            }
        });
        return headerMap;
    }

    /**
     * 获取客户端真实IP地址
     */
    private String getRemoteAddr(ServerHttpRequest request) {
        String ip = request.getHeaders().getFirst("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeaders().getFirst("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeaders().getFirst("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeaders().getFirst("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeaders().getFirst("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddress() != null
                    ? request.getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
        }
        return ip;
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
