package com.company.evote.domain.agenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record AgendaCreateRequest(
        @NotBlank String title,
        @NotNull String type,               // "Vote" | "Survey"
        List<String> options,               // Vote 타입 필수, Survey 타입 불필요
        @NotNull LocalDateTime startDt,
        @NotNull LocalDateTime endDt,
        String selectionMode,               // Vote 전용: "single" | "multiple"
        Integer maxSelections,              // Vote 복수 선택 전용
        @NotNull Boolean isAnonymous,
        @NotNull String resultVisibility,   // "realtime" | "after_end"
        Boolean shuffleOptions,             // Vote 전용
        @NotNull Boolean requireSignature,
        List<Long> targetUserIds,
        List<QuestionDto> questions         // Survey 타입 필수
) {
    /**
     * 설문 질문 생성 요청 DTO (AgendaCreateRequest 내부)
     */
    public record QuestionDto(
            @NotBlank String type,          // "single" | "star" | "text"
            @NotBlank String title,
            @NotNull Integer sortOrder,
            List<String> options            // single 타입 전용 선택지 목록
    ) {}
}
