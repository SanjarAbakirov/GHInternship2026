package com.ghInternship.GHInternship2026.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO (Data Transfer Object) для передачи сообщения пользователя в AI-чат.
 *
 * <p>Соответствует спецификации плана персистентности (Phase 3 &mdash; Step 3.1: Update Chat Request DTO):
 * <ul>
 *   <li><b>message:</b> текст сообщения пользователя (обязательное, от 1 до 2000 символов)</li>
 *   <li><b>conversationId:</b> опциональный идентификатор беседы/сессии (поддерживает JSON-алиасы {@code chatSessionId}, {@code sessionId})</li>
 *   <li><b>modelName:</b> опциональное имя языковой модели AI (поддерживает JSON-алиасы {@code model}, {@code model_name})</li>
 * </ul>
 *
 * @param message текст сообщения от пользователя
 * @param conversationId идентификатор существующей беседы (опционально; если не указан, создается новая)
 * @param modelName имя целевой языковой модели AI (опционально, например "gpt-3.5-turbo", "gpt-4o")
 */
public record ChatRequestDto(
        @NotNull(message = "Message must not be null")
        @NotBlank(message = "Message must not be blank")
        @Size(min = 1, max = 2000, message = "Message must be between 1 and 2000 characters")
        String message,

        @JsonAlias({"chatSessionId", "sessionId"})
        Long conversationId,

        @JsonAlias({"model", "model_name"})
        String modelName
) {
    /**
     * Конструктор для обратной совместимости при отправке только текста сообщения.
     */
    public ChatRequestDto(String message) {
        this(message, null, null);
    }

    /**
     * Конструктор для обратной совместимости при отправке сообщения и идентификатора беседы/сессии.
     */
    public ChatRequestDto(String message, Long conversationId) {
        this(message, conversationId, null);
    }

    /**
     * Алиас для {@link #conversationId()} для обратной совместимости с существующим кодом.
     */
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
     * Алиас для {@link #modelName()}.
     */
    public String model() {
        return modelName;
    }
}
