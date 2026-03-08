package com.xg.translation.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SSE 翻译进度推送事件对象
 * 对应接口：GET /task/{taskId}/progress（text/event-stream）
 * 前端使用 EventSource 监听，每次翻译状态变化时推送一条事件
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SseProgressVO {

    /**
     * 当前步骤标识，前端根据此字段判断进度阶段：
     * translating = 正在调用 AI 翻译某个文件
     * committing  = 正在将翻译结果提交到 GitHub
     * done        = 全部完成（此后 SSE 连接关闭）
     * error       = 某文件翻译失败（不一定是整体失败，可继续翻译其他文件）
     */
    private String step;

    /**
     * 当前正在翻译的文件相对路径，如 docs/guide.md
     * 仅 step=translating 或 step=error 时有值；committing/done 时为 null
     */
    private String file;

    /**
     * 当前翻译的目标语言代码，如 en、ja
     * 仅 step=translating 或 step=error 时有值；committing/done 时为 null
     */
    private String lang;

    /**
     * 翻译进度，取值范围 0-100
     * 0   = 刚开始
     * 90  = 文件翻译完成，正在提交 GitHub
     * 100 = 全部完成
     * -1  = 该文件翻译出错（step=error）
     */
    private int progress;

    /**
     * 展示给用户的进度描述文字，可直接渲染到页面
     * 示例："正在翻译 docs/guide.md → en"、"正在提交到 GitHub..."、"翻译完成"
     */
    private String message;

    /**
     * 构建"翻译中"事件
     */
    public static SseProgressVO translating(String file, String lang, int progress) {
        return new SseProgressVO("translating", file, lang, progress,
                "正在翻译 " + file + " → " + lang);
    }

    /**
     * 构建"提交 GitHub"事件
     */
    public static SseProgressVO committing() {
        return new SseProgressVO("committing", null, null, 90, "正在提交到 GitHub...");
    }

    /**
     * 构建"全部完成"事件
     */
    public static SseProgressVO done() {
        return new SseProgressVO("done", null, null, 100, "翻译完成");
    }

    /**
     * 构建"文件翻译失败"事件
     */
    public static SseProgressVO error(String file, String lang, String reason) {
        return new SseProgressVO("error", file, lang, -1, "翻译失败：" + reason);
    }
}
