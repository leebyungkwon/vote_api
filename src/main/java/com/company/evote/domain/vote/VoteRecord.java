package com.company.evote.domain.vote;

import com.company.evote.domain.agenda.Agenda;
import com.company.evote.domain.agenda.AgendaOption;
import com.company.evote.domain.common.BaseEntity;
import com.company.evote.domain.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "vote_records",
        uniqueConstraints = @UniqueConstraint(
                name = "UQ_VR_AGENDA_USER_OPTION",
                columnNames = {"agenda_id", "user_id", "option_id"}
        ))
public class VoteRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 안건 참조
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agenda_id", nullable = false)
    private Agenda agenda;

    // 선택한 선택지 참조
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_id", nullable = false)
    private AgendaOption option;

    // 투표자
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 기명 투표 시 서명 저장 (익명이면 null)
    @Column(name = "signature", columnDefinition = "TEXT")
    private String signature;

    protected VoteRecord() {}

    public VoteRecord(Agenda agenda, AgendaOption option, User user, String signature) {
        this.agenda = agenda;
        this.option = option;
        this.user = user;
        this.signature = signature;
        initRegDt();
    }

    public Long getId() { return id; }
    public Agenda getAgenda() { return agenda; }
    public AgendaOption getOption() { return option; }
    public User getUser() { return user; }
    public String getSignature() { return signature; }
}
