package com.company.evote.domain.survey;

import com.company.evote.domain.agenda.Agenda;
import com.company.evote.domain.common.BaseEntity;
import com.company.evote.domain.user.User;
import jakarta.persistence.*;

/**
 * 설문 답변 엔티티
 * - single: option_id에 선택지 ID 저장
 * - star: score에 별점 점수(1~5) 저장
 * - text: answer_text에 주관식 텍스트 저장
 */
@Entity
@Table(name = "survey_answers",
        uniqueConstraints = @UniqueConstraint(
                name = "UQ_SA_AGENDA_USER_QUESTION",
                columnNames = {"agenda_id", "user_id", "question_id"}
        ))
public class SurveyAnswer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agenda_id", nullable = false)
    private Agenda agenda;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private SurveyQuestion question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 객관식(single)만 사용, 나머지는 null
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_id")
    private SurveyQuestionOption option;

    // 별점(star)만 사용, 나머지는 null
    @Column(name = "score")
    private Integer score;

    // 주관식(text)만 사용, 나머지는 null
    @Column(name = "answer_text", columnDefinition = "TEXT")
    private String answerText;

    protected SurveyAnswer() {}

    public SurveyAnswer(Agenda agenda, SurveyQuestion question, User user,
                        SurveyQuestionOption option, Integer score, String answerText) {
        this.agenda = agenda;
        this.question = question;
        this.user = user;
        this.option = option;
        this.score = score;
        this.answerText = answerText;
        initRegDt();
    }

    public Long getId() { return id; }
    public Agenda getAgenda() { return agenda; }
    public SurveyQuestion getQuestion() { return question; }
    public User getUser() { return user; }
    public SurveyQuestionOption getOption() { return option; }
    public Integer getScore() { return score; }
    public String getAnswerText() { return answerText; }
}
