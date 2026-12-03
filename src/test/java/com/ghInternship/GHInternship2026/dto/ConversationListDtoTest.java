package com.ghInternship.GHInternship2026.dto;

import com.ghInternship.GHInternship2026.entity.ChatSession;
import com.ghInternship.GHInternship2026.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Модульные тесты для {@link ConversationListDto} в рамках Phase 3 — Step 3.3.
 */
class ConversationListDtoTest {

    @Test
    @DisplayName("Should create ConversationListDto with required metadata fields and optional fields omitted")
    void shouldCreateWithMetadataOnly() {
        LocalDateTime created = LocalDateTime.of(2026, 12, 4, 10, 0);
        LocalDateTime updated = LocalDateTime.of(2026, 12, 4, 10, 15);

        ConversationListDto dto = new ConversationListDto(12L, "Оптимизация SQL", "gpt-4o", created, updated);

        assertThat(dto.id()).isEqualTo(12L);
        assertThat(dto.title()).isEqualTo("Оптимизация SQL");
        assertThat(dto.modelName()).isEqualTo("gpt-4o");
        assertThat(dto.createdAt()).isEqualTo(created);
        assertThat(dto.updatedAt()).isEqualTo(updated);
        assertThat(dto.messageCount()).isNull();
        assertThat(dto.lastMessagePreview()).isNull();
    }

    @Test
    @DisplayName("Should create ConversationListDto with optional messageCount and lastMessagePreview")
    void shouldCreateWithOptionalFields() {
        LocalDateTime created = LocalDateTime.of(2026, 12, 4, 10, 0);
        LocalDateTime updated = LocalDateTime.of(2026, 12, 4, 10, 30);

        ConversationListDto dto = new ConversationListDto(
                15L,
                "Миграция БД",
                "gpt-3.5-turbo",
                created,
                updated,
                8L,
                "Индексы успешно созданы..."
        );

        assertThat(dto.id()).isEqualTo(15L);
        assertThat(dto.title()).isEqualTo("Миграция БД");
        assertThat(dto.modelName()).isEqualTo("gpt-3.5-turbo");
        assertThat(dto.createdAt()).isEqualTo(created);
        assertThat(dto.updatedAt()).isEqualTo(updated);
        assertThat(dto.messageCount()).isEqualTo(8L);
        assertThat(dto.lastMessagePreview()).isEqualTo("Индексы успешно созданы...");
    }

    @Test
    @DisplayName("fromEntity should map ChatSession entity metadata and optional preview fields")
    void shouldMapFromChatSessionEntity() {
        User user = new User("alice", "hash");
        LocalDateTime created = LocalDateTime.of(2026, 12, 1, 9, 0);
        LocalDateTime updated = LocalDateTime.of(2026, 12, 1, 9, 45);
        ChatSession session = new ChatSession(99L, user, "Spring Boot 4", "gemini-1.5-pro", created, updated);

        ConversationListDto basic = ConversationListDto.fromEntity(session);
        assertThat(basic).isNotNull();
        assertThat(basic.id()).isEqualTo(99L);
        assertThat(basic.title()).isEqualTo("Spring Boot 4");
        assertThat(basic.modelName()).isEqualTo("gemini-1.5-pro");
        assertThat(basic.createdAt()).isEqualTo(created);
        assertThat(basic.updatedAt()).isEqualTo(updated);
        assertThat(basic.messageCount()).isNull();
        assertThat(basic.lastMessagePreview()).isNull();

        ConversationListDto enriched = ConversationListDto.fromEntity(session, 14L, "Последний ответ ИИ");
        assertThat(enriched).isNotNull();
        assertThat(enriched.messageCount()).isEqualTo(14L);
        assertThat(enriched.lastMessagePreview()).isEqualTo("Последний ответ ИИ");

        assertThat(ConversationListDto.fromEntity(null)).isNull();
        assertThat(ConversationListDto.fromEntity(null, 0L, null)).isNull();
    }

    @Test
    @DisplayName("Should convert seamlessly between ConversationListDto and ChatSessionResponseDto and serialize to JSON")
    void shouldConvertAndSerializeToJson() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 4, 2, 0);
        ChatSessionResponseDto sessionDto = new ChatSessionResponseDto(
                50L,
                "Тестовая беседа",
                "gpt-4o",
                now,
                now.plusMinutes(3),
                6L,
                "Привет!"
        );

        ConversationListDto listDto = ConversationListDto.fromSessionDto(sessionDto);
        assertThat(listDto).isNotNull();
        assertThat(listDto.id()).isEqualTo(50L);
        assertThat(listDto.modelName()).isEqualTo("gpt-4o");
        assertThat(listDto.messageCount()).isEqualTo(6L);
        assertThat(listDto.toSessionDto()).isEqualTo(sessionDto);

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(listDto);
        assertThat(json)
                .contains("\"id\":50")
                .contains("\"title\":\"Тестовая беседа\"")
                .contains("\"modelName\":\"gpt-4o\"")
                .contains("\"messageCount\":6")
                .contains("\"lastMessagePreview\":\"Привет!\"");
    }
}
