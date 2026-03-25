package com.company.evote.domain.survey;

import com.company.evote.domain.agenda.Agenda;
import com.company.evote.domain.common.BaseEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 설문 질문 엔티티
 * - question_type: single(객관식) / star(별점) / text(주관식)
 */
@Entity
@Table(name = "survey_questions")
public class SurveyQuestion extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agenda_id", nullable = false)
    private Agenda agenda;

    @Column(name = "question_type", nullable = false, length = 10)
    private String questionType; // single | star | text

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<SurveyQuestionOption> options = new ArrayList<>();

    protected SurveyQuestion() {}

    public SurveyQuestion(Agenda agenda, String questionType, String title, Integer sortOrder) {
        this.agenda = agenda;
        this.questionType = questionType;
        this.title = title;
        this.sortOrder = sortOrder;
        initRegDt();
    }

    public void addOption(String content, int sortOrder) {
        this.options.add(new SurveyQuestionOption(this, content, sortOrder));
    }

    public Long getId() { return id; }
    public Agenda getAgenda() { return agenda; }
    public String getQuestionType() { return questionType; }
    public String getTitle() { return title; }
    public Integer getSortOrder() { return sortOrder; }
    public List<SurveyQuestionOption> getOptions() { return options; }
}
