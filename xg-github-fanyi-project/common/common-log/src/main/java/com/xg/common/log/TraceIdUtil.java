package com.xg.common.log;

import org.slf4j.MDC;

import java.util.UUID;

/**
 * 链路追踪工具：通过 MDC（Mapped Diagnostic Context）在日志中自动附加 traceId，
 * 便于在分布式系统中追踪同一请求在各服务间的完整调用链路。
 *
 * <p>使用方式（通常在 Filter 或 Interceptor 中调用）：
 * <pre>
 *   TraceIdUtil.set();          // 请求开始时生成并注入 traceId
 *   // ... 处理业务逻辑，所有日志自动带上 traceId
 *   TraceIdUtil.clear();        // 请求结束时清除，防止线程池复用时串号
 * </pre>
 *
 * <p>logback.xml 中配置 %X{traceId} 即可在日志中打印。
 */
public class TraceIdUtil {

    public static final String TRACE_ID_KEY = "traceId";
    public static final String HEADER_TRACE_ID = "X-Trace-Id";

    private TraceIdUtil() {}

    /** 生成并注入 traceId */
    public static String set() {
        String traceId = UUID.randomUUID().toString().replace("-", "");
        MDC.put(TRACE_ID_KEY, traceId);
        return traceId;
    }

    /** 注入指定 traceId（用于从上游服务透传过来的 traceId） */
    public static void set(String traceId) {
        MDC.put(TRACE_ID_KEY, traceId);
    }

    /** 获取当前 traceId */
    public static String get() {
        return MDC.get(TRACE_ID_KEY);
    }

    /** 清除 traceId（请求结束时调用） */
    public static void clear() {
        MDC.remove(TRACE_ID_KEY);
    }
}
