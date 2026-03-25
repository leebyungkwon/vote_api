package com.company.evote.domain.agenda.dto;

import com.company.evote.domain.survey.SurveyQuestion;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 설문 질문 응답 DTO
 */
public record SurveyQuestionDto(
        Long id,
        String type,
        String title,
        Integer sortOrder,
        List<OptionDto> options
) {
    public record OptionDto(Long id, String content, Integer sortOrder) {}

    public static SurveyQuestionDto of(SurveyQuestion question) {
        List<OptionDto> optionDtos = question.getOptions().stream()
                .map(o -> new OptionDto(o.getId(), o.getContent(), o.getSortOrder()))
                .collect(Collectors.toList());

        return new SurveyQuestionDto(
                question.getId(),
                question.getQuestionType(),
                question.getTitle(),
                question.getSortOrder(),
                optionDtos
        );
    }
}
