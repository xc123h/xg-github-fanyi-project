package com.xg.auth.model.param;

import lombok.Data;

/**
 * 更新用户配置请求参数
 * 对应接口：PUT /auth/settings
 * 所有字段均为可选，仅传入需要修改的字段即可
 */
@Data
public class UpdateSettingsParam {

    /**
     * 用户自带的 OpenRouter API Key
     * 传入后覆盖已保存的 Key；传 null 或不传则保持不变
     * 示例：sk-or-v1-xxxxxxxxxxxxxxxx
     */
    private String openrouterApiKey;

    /**
     * 用户默认使用的 AI 模型 ID
     * 传入后覆盖已保存的模型；传 null 或不传则保持不变
     * 可选值：openai/gpt-4o-mini、openai/gpt-4o、anthropic/claude-3.5-sonnet 等
     */
    private String defaultModel;
}
