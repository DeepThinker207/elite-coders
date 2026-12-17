package com.elite.common.response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommonResponseDtosTest {

    @Test
    @DisplayName("success response carries data and no errors")
    void successResponseCarriesDataAndNoErrors() {
        ApiResponse<String> response = ApiResponse.success("created");

        assertThat(response.success()).isTrue();
        assertThat(response.message()).isEqualTo("OK");
        assertThat(response.data()).isEqualTo("created");
        assertThat(response.errors()).isEmpty();
    }

    @Test
    @DisplayName("success response supports a custom message")
    void successResponseSupportsCustomMessage() {
        ApiResponse<Long> response = ApiResponse.success(7L, "Profile saved");

        assertThat(response.success()).isTrue();
        assertThat(response.message()).isEqualTo("Profile saved");
        assertThat(response.data()).isEqualTo(7L);
    }

    @Test
    @DisplayName("failure response carries message and copied field errors")
    void failureResponseCarriesMessageAndCopiedFieldErrors() {
        Map<String, String> errors = new HashMap<>();
        errors.put("email", "Email is required");

        ApiResponse<Object> response = ApiResponse.failure("Validation failed", errors);
        errors.put("email", "Changed after creation");

        assertThat(response.success()).isFalse();
        assertThat(response.message()).isEqualTo("Validation failed");
        assertThat(response.data()).isNull();
        assertThat(response.errors()).containsEntry("email", "Email is required");
        assertThatThrownBy(() -> response.errors().put("name", "Unexpected"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("error response records status details and error path")
    void errorResponseRecordsStatusDetailsAndPath() {
        Map<String, String> fieldErrors = Map.of("title", "Title is required");
        Instant timestamp = Instant.parse("2026-12-18T00:00:00Z");

        ErrorResponse response = new ErrorResponse(
                timestamp,
                400,
                "Bad Request",
                "Validation failed",
                "/api/projects",
                fieldErrors
        );

        assertThat(response.timestamp()).isEqualTo(timestamp);
        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error()).isEqualTo("Bad Request");
        assertThat(response.message()).isEqualTo("Validation failed");
        assertThat(response.path()).isEqualTo("/api/projects");
        assertThat(response.fieldErrors()).containsEntry("title", "Title is required");
    }

    @Test
    @DisplayName("error response rejects non-error HTTP status")
    void errorResponseRejectsNonErrorHttpStatus() {
        assertThatThrownBy(() -> new ErrorResponse(200, "OK", "Success", "/api/projects", Map.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("HTTP error status");
    }
}
