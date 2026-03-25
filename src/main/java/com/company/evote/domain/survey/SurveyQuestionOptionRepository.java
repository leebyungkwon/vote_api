package com.company.evote.domain.survey;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SurveyQuestionOptionRepository extends JpaRepository<SurveyQuestionOption, Long> {

    // 질문 ID로 선택지 목록 정렬 조회
    List<SurveyQuestionOption> findByQuestionIdOrderBySortOrderAsc(Long questionId);
}
