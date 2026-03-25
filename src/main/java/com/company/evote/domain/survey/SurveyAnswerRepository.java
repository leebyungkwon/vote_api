package com.company.evote.domain.survey;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SurveyAnswerRepository extends JpaRepository<SurveyAnswer, Long> {

    // 안건 ID로 전체 답변 조회 (통계 집계용)
    List<SurveyAnswer> findByAgendaId(Long agendaId);

    // 안건 + 질문 + 사용자 기준 조회 (중복 확인용)
    boolean existsByAgendaIdAndQuestionIdAndUserId(Long agendaId, Long questionId, Long userId);
}
