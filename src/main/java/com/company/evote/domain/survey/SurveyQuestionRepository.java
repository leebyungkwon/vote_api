package com.company.evote.domain.survey;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SurveyQuestionRepository extends JpaRepository<SurveyQuestion, Long> {

    // 안건 ID로 질문 목록 정렬 조회
    List<SurveyQuestion> findByAgendaIdOrderBySortOrderAsc(Long agendaId);
}
