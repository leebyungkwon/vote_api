package com.company.evote.domain.agenda.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * 설문 답변 제출 요청 DTO
 * - answers: questionId → 답변값 (single: optionIndex(0-based), star: 점수(1~5), text: 문자열)
 * - signature: 서명 base64 이미지 (requireSignature=true 인 경우 필수)
 */
public record SurveyAnswerRequest(
        @NotNull Map<Long, Object> answers,
        String signature
) {}
