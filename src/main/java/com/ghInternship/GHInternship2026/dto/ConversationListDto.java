package com.ghInternship.GHInternship2026.dto;

import com.ghInternship.GHInternship2026.entity.ChatSession;

import java.time.LocalDateTime;

/**
 * DTO для представления элемента списка бесед (метаданных диалога).
 *
 * <p>Соответствует спецификации плана персистентности (Phase 3 &mdash; Step 3.3: Create Conversation List DTO):
 * <ul>
 *   <li><b>id:</b> уникальный идентификатор беседы (conversation ID)</li>
 *   <li><b>title:</b> заголовок (тема) диалога</li>
 *   <li><b>modelName:</b> имя используемой модели AI (например, "gpt-3.5-turbo", "gpt-4o")</li>
 *   <li><b>createdAt / updatedAt:</b> временные метки создания и последнего обновления</li>
 *   <li><b>messageCount:</b> (опционально) количество сообщений в беседе</li>
 *   <li><b>lastMessagePreview:</b> (опционально) краткое превью последнего сообщения</li>
 * </ul>
 *
 * @param id уникальный идентификатор диалога
 * @param title заголовок диалога
 * @param modelName имя используемой языковой модели AI
 * @param createdAt время создания диалога
 * @param updatedAt время последнего обновления диалога
 * @param messageCount опциональное количество сообщений в беседе
 * @param lastMessagePreview опциональное превью последнего сообщения
 */
public record ConversationListDto(
        Long id,
        String title,
        String modelName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long messageCount,
        String lastMessagePreview
) {
    /**
     * Конструктор с базовыми метаданными беседы без опциональных полей (messageCount / lastMessagePreview).
     */
    public ConversationListDto(
            Long id,
            String title,
            String modelName,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this(id, title, modelName, createdAt, updatedAt, null, null);
    }

    /**
     * Фабричный метод создания {@link ConversationListDto} из JPA-сущности {@link ChatSession}.
     *
     * @param conversation сущность диалога
     * @return DTO с метаданными или {@code null}, если сущность отсутствует
     */
    public static ConversationListDto fromEntity(ChatSession conversation) {
        if (conversation == null) {
            return null;
        }
        return new ConversationListDto(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getModelName(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }

    /**
     * Фабричный метод создания {@link ConversationListDto} из JPA-сущности {@link ChatSession}
     * с заполнением опциональных полей счетчика сообщений и превью.
     *
     * @param conversation сущность диалога
     * @param messageCount количество сообщений в диалоге
     * @param lastMessagePreview фрагмент последнего сообщения
     * @return DTO с полными метаданными или {@code null}, если сущность отсутствует
     */
    public static ConversationListDto fromEntity(
            ChatSession conversation,
            Long messageCount,
            String lastMessagePreview
    ) {
        if (conversation == null) {
            return null;
        }
        return new ConversationListDto(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getModelName(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt(),
                messageCount,
                lastMessagePreview
        );
    }

    /**
     * Конвертация из {@link ChatSessionResponseDto}.
     *
     * @param sessionDto DTO сессии чата
     * @return экземпляр {@link ConversationListDto} или {@code null}
     */
    public static ConversationListDto fromSessionDto(ChatSessionResponseDto sessionDto) {
        if (sessionDto == null) {
            return null;
        }
        return new ConversationListDto(
                sessionDto.id(),
                sessionDto.title(),
                sessionDto.modelName(),
                sessionDto.createdAt(),
                sessionDto.updatedAt(),
                sessionDto.messageCount(),
                sessionDto.lastMessagePreview()
        );
    }

    /**
     * Преобразовать в {@link ChatSessionResponseDto}.
     *
     * @return эквивалентный экземпляр {@link ChatSessionResponseDto}
     */
    public ChatSessionResponseDto toSessionDto() {
        return new ChatSessionResponseDto(
                id,
                title,
                modelName,
                createdAt,
                updatedAt,
                messageCount != null ? messageCount : 0L,
                lastMessagePreview
        );
    }
}
