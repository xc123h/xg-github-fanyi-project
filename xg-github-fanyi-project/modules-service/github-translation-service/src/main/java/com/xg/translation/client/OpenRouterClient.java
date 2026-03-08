package com.xg.translation.client;

import com.xg.common.core.exception.BusinessException;
import com.xg.common.core.common.ErrorCode;
import com.xg.translation.properties.OpenRouterProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenRouterClient {

    private final RestTemplate restTemplate;
    private final OpenRouterProperties properties;

    private static final String TRANSLATE_PROMPT =
            "你是一名专业的技术文档翻译员。请将以下 Markdown 文档翻译成 %s。\n" +
            "要求：\n" +
            "1. 保持 Markdown 格式不变，包括代码块、链接、图片等\n" +
            "2. 代码块内的代码不翻译，仅翻译注释\n" +
            "3. 保持专业术语的准确性\n" +
            "4. 直接返回翻译后的 Markdown 内容，不要添加任何前缀或说明\n\n" +
            "原文内容：\n%s";

    /**
     * 翻译 Markdown 文档
     *
     * @param content        原始 Markdown 内容
     * @param targetLanguage 目标语言代码，如 en、ja
     * @param userApiKey     用户自带的 API Key（优先使用），为空时使用平台默认
     * @param model          使用的模型，为空时使用默认模型
     */
    public String translate(String content, String targetLanguage,
                            String userApiKey, String model) {
        String apiKey = (userApiKey != null && !userApiKey.isBlank())
                ? userApiKey : properties.getApiKey();
        String useModel = (model != null && !model.isBlank())
                ? model : properties.getDefaultModel();

        String prompt = String.format(TRANSLATE_PROMPT, getLanguageName(targetLanguage), content);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", useModel);

        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        messages.add(userMessage);
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", properties.getMaxTokens());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        ResponseEntity<Map> resp = restTemplate.exchange(
                properties.getBaseUrl() + "/chat/completions",
                HttpMethod.POST,
                new HttpEntity<>(requestBody, headers),
                Map.class);

        return extractContent(resp.getBody());
    }

    @SuppressWarnings("unchecked")
    private String extractContent(Map<String, Object> body) {
        if (body == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "OpenRouter 返回为空");
        }
        try {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "解析 AI 翻译结果失败");
        }
    }

    private String getLanguageName(String code) {
        Map<String, String> map = Map.ofEntries(
                Map.entry("en", "English"),
                Map.entry("zh-CN", "简体中文"),
                Map.entry("zh-TW", "繁體中文"),
                Map.entry("ja", "日本語"),
                Map.entry("ko", "한국어"),
                Map.entry("es", "Español"),
                Map.entry("fr", "Français"),
                Map.entry("de", "Deutsch"),
                Map.entry("pt", "Português"),
                Map.entry("ru", "Русский"),
                Map.entry("ar", "العربية"),
                Map.entry("hi", "हिन्दी"),
                Map.entry("it", "Italiano"),
                Map.entry("nl", "Nederlands"),
                Map.entry("pl", "Polski"),
                Map.entry("tr", "Türkçe"),
                Map.entry("vi", "Tiếng Việt"),
                Map.entry("th", "ภาษาไทย"),
                Map.entry("id", "Bahasa Indonesia"),
                Map.entry("ms", "Bahasa Melayu")
        );
        return map.getOrDefault(code, code);
    }
}
