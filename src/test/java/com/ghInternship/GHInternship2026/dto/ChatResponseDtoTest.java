package com.ghInternship.GHInternship2026.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ChatResponseDtoTest {

    @Test
    @DisplayName("Single-argument constructor should automatically set timestamp")
    void singleArgConstructorShouldSetTimestamp() {
        ChatResponseDto dto = new ChatResponseDto("AI reply text");
        assertThat(dto.response()).isEqualTo("AI reply text");
        assertThat(dto.timestamp()).isNotNull();
        assertThat(dto.timestamp()).isBeforeOrEqualTo(LocalDateTime.now());
        assertThat(dto.conversationId()).isNull();
        assertThat(dto.conversationTitle()).isNull();
        assertThat(dto.newConversation()).isNull();
    }

    @Test
    @DisplayName("Explicit constructor should preserve custom timestamp")
    void explicitConstructorShouldPreserveTimestamp() {
        LocalDateTime customTime = LocalDateTime.of(2026, 11, 3, 12, 0);
        ChatResponseDto dto = new ChatResponseDto("Custom reply", customTime);
        assertThat(dto.response()).isEqualTo("Custom reply");
        assertThat(dto.timestamp()).isEqualTo(customTime);
        assertThat(dto.chatSessionId()).isNull();
        assertThat(dto.conversationId()).isNull();
    }

    @Test
    @DisplayName("Should support chatSessionId / conversationId in constructor and aliases")
    void shouldSupportChatSessionId() {
        LocalDateTime time = LocalDateTime.now();
        ChatResponseDto dto = new ChatResponseDto(99L, "Response with session", time);
        assertThat(dto.conversationId()).isEqualTo(99L);
        assertThat(dto.chatSessionId()).isEqualTo(99L);
        assertThat(dto.sessionId()).isEqualTo(99L);
        assertThat(dto.response()).isEqualTo("Response with session");
        assertThat(dto.timestamp()).isEqualTo(time);

        ChatResponseDto dtoWithoutTime = new ChatResponseDto(100L, "Auto timestamp");
        assertThat(dtoWithoutTime.conversationId()).isEqualTo(100L);
        assertThat(dtoWithoutTime.chatSessionId()).isEqualTo(100L);
        assertThat(dtoWithoutTime.timestamp()).isNotNull();
    }

    @Test
    @DisplayName("Should support conversationId, conversationTitle, newConversation flag and keep response/timestamp")
    void shouldSupportFullConversationMetadata() {
        LocalDateTime time = LocalDateTime.of(2026, 12, 3, 1, 58);
        ChatResponseDto dto = new ChatResponseDto(
                55L,
                "Миграция на PostgreSQL",
                true,
                "Ответ о настройке Hibernate",
                time
        );

        assertThat(dto.conversationId()).isEqualTo(55L);
        assertThat(dto.chatSessionId()).isEqualTo(55L);
        assertThat(dto.sessionId()).isEqualTo(55L);
        assertThat(dto.conversationTitle()).isEqualTo("Миграция на PostgreSQL");
        assertThat(dto.title()).isEqualTo("Миграция на PostgreSQL");
        assertThat(dto.newConversation()).isTrue();
        assertThat(dto.response()).isEqualTo("Ответ о настройке Hibernate");
        assertThat(dto.timestamp()).isEqualTo(time);
    }

    @Test
    @DisplayName("Should serialize to JSON with conversationId, conversationTitle, newConversation, chatSessionId, response and timestamp")
    void shouldSerializeAndDeserializeJsonCorrectly() {
        ObjectMapper mapper = new ObjectMapper();

        LocalDateTime time = LocalDateTime.of(2026, 12, 3, 1, 58, 10);
        ChatResponseDto dto = new ChatResponseDto(77L, "Архитектура БД", true, "Ответ AI", time);

        String json = mapper.writeValueAsString(dto);
        assertThat(json)
                .contains("\"conversationId\":77")
                .contains("\"chatSessionId\":77")
                .contains("\"conversationTitle\":\"Архитектура БД\"")
                .contains("\"newConversation\":true")
                .contains("\"response\":\"Ответ AI\"")
                .contains("\"timestamp\"");

        // Десериализация с legacy полем chatSessionId также должна работать
        String legacyJson = "{\"chatSessionId\":88,\"conversationTitle\":\"Старый формат\",\"newConversation\":false,\"response\":\"Привет\"}";
        ChatResponseDto parsed = mapper.readValue(legacyJson, ChatResponseDto.class);
        assertThat(parsed.conversationId()).isEqualTo(88L);
        assertThat(parsed.chatSessionId()).isEqualTo(88L);
        assertThat(parsed.conversationTitle()).isEqualTo("Старый формат");
        assertThat(parsed.newConversation()).isFalse();
        assertThat(parsed.response()).isEqualTo("Привет");
    }
}
