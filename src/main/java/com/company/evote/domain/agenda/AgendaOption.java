package com.company.evote.domain.agenda;

import com.company.evote.domain.common.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "agenda_options")
public class AgendaOption extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agenda_id", nullable = false)
    private Agenda agenda;

    @Column(nullable = false)
    private String content;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected AgendaOption() {}

    public AgendaOption(Agenda agenda, String content, int sortOrder) {
        this.agenda = agenda;
        this.content = content;
        this.sortOrder = sortOrder;
        initRegDt();
    }

    public Long getId() { return id; }
    public String getContent() { return content; }
    public int getSortOrder() { return sortOrder; }
}
