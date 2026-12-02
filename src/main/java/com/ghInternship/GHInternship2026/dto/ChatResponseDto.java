package com.ghInternship.GHInternship2026.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

/**
 * DTO ответа от AI-сервиса чата.
 *
 * <p>Соответствует спецификации (Phase 3 &mdash; Step 3.2: Update Chat Response DTO):
 * <ul>
 *   <li><b>conversationId:</b> идентификатор беседы/сессии (поддерживает обратную совместимость с {@code chatSessionId})</li>
 *   <li><b>conversationTitle:</b> заголовок (тема) беседы</li>
 *   <li><b>newConversation:</b> опциональный флаг, указывающий, была ли создана новая беседа при текущем запросе</li>
 *   <li><b>response:</b> текст ответа нейросети</li>
 *   <li><b>timestamp:</b> время генерации ответа</li>
 * </ul>
 *
 * @param conversationId идентификатор сессии диалога (созданной или существующей)
 * @param conversationTitle заголовок темы диалога (опционально)
 * @param newConversation флаг создания новой беседы (опционально: {@code true} для первого сообщения в новой беседе)
 * @param response текст ответа нейросети
 * @param timestamp время генерации ответа
 */
public record ChatResponseDto(
        @JsonAlias({"chatSessionId", "sessionId"})
        Long conversationId,
        String conversationTitle,
        Boolean newConversation,
        String response,
        LocalDateTime timestamp
) {
    /**
     * Конструктор для обратной совместимости при передаче только ответа AI.
     */
    public ChatResponseDto(String response) {
        this(null, null, null, response, LocalDateTime.now());
    }

    /**
     * Конструктор для обратной совместимости с ответом AI и временем.
     */
    public ChatResponseDto(String response, LocalDateTime timestamp) {
        this(null, null, null, response, timestamp);
    }

    /**
     * Конструктор для обратной совместимости с идентификатором беседы и ответом AI.
     */
    public ChatResponseDto(Long conversationId, String response) {
        this(conversationId, null, null, response, LocalDateTime.now());
    }

    /**
     * Конструктор для обратной совместимости с идентификатором беседы, ответом AI и временем.
     */
    public ChatResponseDto(Long conversationId, String response, LocalDateTime timestamp) {
        this(conversationId, null, null, response, timestamp);
    }

    /**
     * Алиас для {@link #conversationId()} — сохраняет 100% обратную совместимость с клиентами,
     * ожидающими поле {@code chatSessionId} как в Java-коде, так и в JSON-ответе.
     */
    @JsonProperty(value = "chatSessionId", access = JsonProperty.Access.READ_ONLY)
    public Long chatSessionId() {
        return conversationId;
    }

    /**
     * Алиас для {@link #conversationId()}.
     */
    public Long sessionId() {
        return conversationId;
    }

    /**
     * Алиас для {@link #conversationTitle()}.
     */
    public String title() {
        return conversationTitle;
    }
}
