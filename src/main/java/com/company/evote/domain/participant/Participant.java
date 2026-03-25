package com.company.evote.domain.participant;

import com.company.evote.domain.agenda.Agenda;
import com.company.evote.domain.common.BaseEntity;
import com.company.evote.domain.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "participants",
       uniqueConstraints = @UniqueConstraint(name = "UQ_PARTICIPANTS_AGENDA_USER",
                                             columnNames = {"agenda_id", "user_id"}))
public class Participant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agenda_id", nullable = false)
    private Agenda agenda;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipantStatus status;

    @Column(name = "voted_at")
    private LocalDateTime votedAt;

    // 서명 필수 설문에서 제출 시 저장 (base64 이미지), 투표/서명 미설정 시 null
    @Column(name = "signature", columnDefinition = "TEXT")
    private String signature;

    protected Participant() {}

    public Participant(Agenda agenda, User user) {
        this.agenda = agenda;
        this.user = user;
        this.status = ParticipantStatus.PENDING;
        initRegDt();
    }

    // 투표/설문 제출 완료 처리
    public void markAsVoted(String signature) {
        this.status = ParticipantStatus.VOTED;
        this.votedAt = LocalDateTime.now();
        this.signature = signature;
    }

    public Long getId() { return id; }
    public Agenda getAgenda() { return agenda; }
    public User getUser() { return user; }
    public ParticipantStatus getStatus() { return status; }
    public LocalDateTime getVotedAt() { return votedAt; }
    public String getSignature() { return signature; }
}
