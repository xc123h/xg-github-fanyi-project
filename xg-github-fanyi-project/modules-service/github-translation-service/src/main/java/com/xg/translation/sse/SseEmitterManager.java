package com.xg.translation.sse;

import com.alibaba.fastjson2.JSON;
import com.xg.translation.model.vo.SseProgressVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class SseEmitterManager {

    private final ConcurrentHashMap<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    /**
     * 创建并注册 SSE 连接（超时 300s）
     */
    public SseEmitter createEmitter(Long taskId) {
        SseEmitter emitter = new SseEmitter(300_000L);
        emitters.put(taskId, emitter);

        emitter.onCompletion(() -> emitters.remove(taskId));
        emitter.onTimeout(() -> emitters.remove(taskId));
        emitter.onError(e -> emitters.remove(taskId));

        return emitter;
    }

    /**
     * 向指定任务推送进度事件
     */
    public void sendProgress(Long taskId, SseProgressVO progress) {
        SseEmitter emitter = emitters.get(taskId);
        if (emitter == null) {
            return;
        }
        try {
            emitter.send(SseEmitter.event().data(JSON.toJSONString(progress)));
        } catch (IOException e) {
            log.warn("[SSE] 推送进度失败 taskId={}", taskId, e);
            emitters.remove(taskId);
        }
    }

    /**
     * 完成并关闭 SSE 连接
     */
    public void complete(Long taskId) {
        SseEmitter emitter = emitters.get(taskId);
        if (emitter != null) {
            emitter.complete();
            emitters.remove(taskId);
        }
    }
}
