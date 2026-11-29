package com.ghInternship.GHInternship2026.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ChatRequestDtoTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Valid ChatRequestDto should have no violations")
    void validDtoShouldHaveNoViolations() {
        ChatRequestDto dto = new ChatRequestDto("Hello AI! How can you assist me?");
        Set<ConstraintViolation<ChatRequestDto>> violations = validator.validate(dto);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Null message should cause violation")
    void nullMessageShouldCauseViolation() {
        ChatRequestDto dto = new ChatRequestDto(null);
        Set<ConstraintViolation<ChatRequestDto>> violations = validator.validate(dto);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getMessage().contains("must not be null"));
    }

    @Test
    @DisplayName("Blank message should cause violation")
    void blankMessageShouldCauseViolation() {
        ChatRequestDto dto = new ChatRequestDto("    ");
        Set<ConstraintViolation<ChatRequestDto>> violations = validator.validate(dto);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getMessage().contains("must not be blank"));
    }

    @Test
    @DisplayName("Message exceeding 2000 characters should cause violation")
    void oversizedMessageShouldCauseViolation() {
        String longMessage = "a".repeat(2001);
        ChatRequestDto dto = new ChatRequestDto(longMessage);
        Set<ConstraintViolation<ChatRequestDto>> violations = validator.validate(dto);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getMessage().contains("between 1 and 2000 characters"));
    }

    @Test
    @DisplayName("ChatRequestDto should support optional chatSessionId and alias sessionId()")
    void shouldSupportChatSessionId() {
        ChatRequestDto withSession = new ChatRequestDto("Hello again", 42L);
        assertThat(withSession.message()).isEqualTo("Hello again");
        assertThat(withSession.conversationId()).isEqualTo(42L);
        assertThat(withSession.chatSessionId()).isEqualTo(42L);
        assertThat(withSession.sessionId()).isEqualTo(42L);
        assertThat(withSession.modelName()).isNull();
        assertThat(withSession.model()).isNull();

        ChatRequestDto withoutSession = new ChatRequestDto("First message");
        assertThat(withoutSession.conversationId()).isNull();
        assertThat(withoutSession.chatSessionId()).isNull();
        assertThat(withoutSession.sessionId()).isNull();
        assertThat(withoutSession.modelName()).isNull();
    }

    @Test
    @DisplayName("ChatRequestDto should support optional conversationId and modelName")
    void shouldSupportConversationIdAndModelName() {
        ChatRequestDto dto = new ChatRequestDto("Проанализируй архитектуру", 105L, "gpt-4o");

        assertThat(dto.message()).isEqualTo("Проанализируй архитектуру");
        assertThat(dto.conversationId()).isEqualTo(105L);
        assertThat(dto.chatSessionId()).isEqualTo(105L);
        assertThat(dto.sessionId()).isEqualTo(105L);
        assertThat(dto.modelName()).isEqualTo("gpt-4o");
        assertThat(dto.model()).isEqualTo("gpt-4o");

        Set<ConstraintViolation<ChatRequestDto>> violations = validator.validate(dto);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("ChatRequestDto should deserialize from JSON with conversationId or chatSessionId and modelName")
    void shouldDeserializeFromJsonCorrectly() throws Exception {
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();

        // 1. JSON с conversationId и modelName
        String json1 = "{\"message\":\"Привет\",\"conversationId\":55,\"modelName\":\"gpt-4o\"}";
        ChatRequestDto dto1 = mapper.readValue(json1, ChatRequestDto.class);
        assertThat(dto1.message()).isEqualTo("Привет");
        assertThat(dto1.conversationId()).isEqualTo(55L);
        assertThat(dto1.chatSessionId()).isEqualTo(55L);
        assertThat(dto1.modelName()).isEqualTo("gpt-4o");

        // 2. JSON со старыми алиасами chatSessionId и model
        String json2 = "{\"message\":\"Второй вопрос\",\"chatSessionId\":77,\"model\":\"gemini-1.5-pro\"}";
        ChatRequestDto dto2 = mapper.readValue(json2, ChatRequestDto.class);
        assertThat(dto2.message()).isEqualTo("Второй вопрос");
        assertThat(dto2.conversationId()).isEqualTo(77L);
        assertThat(dto2.chatSessionId()).isEqualTo(77L);
        assertThat(dto2.modelName()).isEqualTo("gemini-1.5-pro");
        assertThat(dto2.model()).isEqualTo("gemini-1.5-pro");
    }
}

