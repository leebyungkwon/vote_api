package com.company.evote.domain.agenda.dto;

import com.company.evote.domain.agenda.Agenda;
import com.company.evote.domain.participant.Participant;
import com.company.evote.domain.participant.ParticipantStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record AgendaResponse(
        Long id,
        String type,
        String title,
        String selectionMode,
        Integer maxSelections,
        Boolean isAnonymous,
        String resultVisibility,
        Boolean shuffleOptions,
        Boolean requireSignature,
        LocalDateTime startDt,
        LocalDateTime endDt,
        Long creatorId,
        List<String> options,
        List<Long> targetUserIds,
        LocalDateTime regDt,
        Progress progress,
        String myStatus,
        Map<String, Integer> results,                       // Vote 결과 (null 가능)
        Map<String, List<VoterInfo>> optionVoters,          // 기명 투표 시 선택지별 투표자 목록
        List<SurveyQuestionDto> questions,                  // Survey 질문 목록 (null 가능)
        Map<String, Object> surveyStats                     // Survey 통계 (null 가능)
) {
    public record Progress(int current, int total) {}

    // 기명 투표자 정보
    public record VoterInfo(Long userId, String signature) {}

    // Vote 타입 생성 (questions/surveyStats null)
    public static AgendaResponse of(Agenda agenda, List<Participant> participants, Long currentUserId) {
        return of(agenda, participants, currentUserId, null, null, null, null);
    }

    // Survey 타입 생성 (questions/surveyStats 포함)
    public static AgendaResponse of(Agenda agenda, List<Participant> participants, Long currentUserId,
                                    List<SurveyQuestionDto> questions, Map<String, Object> surveyStats,
                                    Map<String, Integer> results) {
        return of(agenda, participants, currentUserId, questions, surveyStats, results, null);
    }

    // 기명 투표 결과 포함 생성
    public static AgendaResponse of(Agenda agenda, List<Participant> participants, Long currentUserId,
                                    List<SurveyQuestionDto> questions, Map<String, Object> surveyStats,
                                    Map<String, Integer> results, Map<String, List<VoterInfo>> optionVoters) {
        int total = participants.size();
        int current = (int) participants.stream()
                .filter(p -> p.getStatus() == ParticipantStatus.VOTED)
                .count();

        String myStatus = participants.stream()
                .filter(p -> p.getUser().getId().equals(currentUserId))
                .map(p -> p.getStatus().name())
                .findFirst()
                .orElse(null);

        return new AgendaResponse(
                agenda.getId(),
                agenda.getType(),
                agenda.getTitle(),
                agenda.getSelectionMode(),
                agenda.getMaxSelections(),
                agenda.getIsAnonymous(),
                agenda.getResultVisibility(),
                agenda.getShuffleOptions(),
                agenda.getRequireSignature(),
                agenda.getStartDt(),
                agenda.getEndDt(),
                agenda.getCreator().getId(),
                agenda.getOptions().stream()
                        .map(o -> o.getContent())
                        .collect(Collectors.toList()),
                participants.stream()
                        .map(p -> p.getUser().getId())
                        .collect(Collectors.toList()),
                agenda.getRegDt(),
                new Progress(current, total),
                myStatus,
                results,
                optionVoters,
                questions,
                surveyStats
        );
    }
}
