package com.company.evote.domain.survey;

import com.company.evote.domain.common.BaseEntity;
import jakarta.persistence.*;

/**
 * 설문 객관식 질문의 선택지 엔티티
 * - question_type == "single" 인 질문에만 사용
 */
@Entity
@Table(name = "survey_question_options")
public class SurveyQuestionOption extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private SurveyQuestion question;

    @Column(name = "content", nullable = false, length = 500)
    private String content;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    protected SurveyQuestionOption() {}

    public SurveyQuestionOption(SurveyQuestion question, String content, Integer sortOrder) {
        this.question = question;
        this.content = content;
        this.sortOrder = sortOrder;
        initRegDt();
    }

    public Long getId() { return id; }
    public SurveyQuestion getQuestion() { return question; }
    public String getContent() { return content; }
    public Integer getSortOrder() { return sortOrder; }
}
