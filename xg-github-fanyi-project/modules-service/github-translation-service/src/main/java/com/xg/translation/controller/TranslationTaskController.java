package com.xg.translation.controller;

import com.xg.common.core.common.BaseResponse;
import com.xg.common.core.common.ResultUtils;
import com.xg.common.core.page.PageResult;
import com.xg.translation.model.param.StartTaskParam;
import com.xg.translation.model.vo.TaskVO;
import com.xg.translation.service.TranslationTaskService;
import com.xg.translation.sse.SseEmitterManager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TranslationTaskController {

    private final TranslationTaskService taskService;
    private final SseEmitterManager sseEmitterManager;

    /**
     * 3.1 触发翻译
     */
    @PostMapping("/start")
    public BaseResponse<Map<String, Long>> startTask(@RequestHeader("X-User-Id") Long userId,
                                                      @RequestBody StartTaskParam param) {
        Long taskId = taskService.startTask(userId, param);
        return ResultUtils.success(Map.of("taskId", taskId));
    }

    /**
     * 3.2 任务详情
     */
    @GetMapping("/{taskId}")
    public BaseResponse<TaskVO> getTask(@RequestHeader("X-User-Id") Long userId,
                                         @PathVariable Long taskId) {
        TaskVO vo = taskService.getTaskVO(userId, taskId);
        return ResultUtils.success(vo);
    }

    /**
     * 3.3 SSE 实时进度推送
     * 前端使用 EventSource 监听，响应类型为 text/event-stream
     */
    @GetMapping(value = "/{taskId}/progress", produces = "text/event-stream")
    public SseEmitter progress(@PathVariable Long taskId) {
        return sseEmitterManager.createEmitter(taskId);
    }

    /**
     * 3.4 任务列表（按仓库）
     */
    @GetMapping("/list")
    public BaseResponse<PageResult<TaskVO>> listTasks(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam Long repoId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<TaskVO> result = taskService.listTasks(userId, repoId, current, pageSize);
        return ResultUtils.success(result);
    }
}
