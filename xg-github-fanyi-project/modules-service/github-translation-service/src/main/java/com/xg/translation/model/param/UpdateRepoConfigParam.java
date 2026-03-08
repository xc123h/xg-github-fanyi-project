package com.xg.translation.model.param;

import lombok.Data;

import java.util.List;

/**
 * 更新仓库翻译配置请求参数
 * 对应接口：PUT /repo/{id}/config
 * 所有字段均为可选，仅传入需要修改的字段即可
 */
@Data
public class UpdateRepoConfigParam {

    /**
     * 基准（源）语言代码，如 zh-CN、en
     * 翻译时以该语言的文档作为原文进行翻译
     * 传 null 则保持不变
     */
    private String sourceLanguage;

    /**
     * 目标翻译语言列表，如 ["en","ja","ko"]
     * 语言代码参考：en/zh-CN/zh-TW/ja/ko/es/fr/de 等
     * 传 null 则保持不变；传空数组则清空目标语言配置
     */
    private List<String> targetLanguages;

    /**
     * 忽略的文件/目录路径列表，如 ["node_modules/","CHANGELOG.md","docs/internal/"]
     * 配置后，翻译时将跳过这些路径下的文件
     * 传 null 则保持不变；传空数组则清空忽略规则
     */
    private List<String> ignorePaths;

    /**
     * 翻译使用的 AI 模型 ID，如 openai/gpt-4o-mini、anthropic/claude-3.5-sonnet
     * 传 null 则保持不变；若用户未配置则使用平台默认模型
     */
    private String aiModel;
}
