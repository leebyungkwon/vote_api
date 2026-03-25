package com.company.evote.domain.agenda;

import com.company.evote.domain.common.BaseEntity;
import com.company.evote.domain.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "agendas")
public class Agenda extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 안건 유형: Vote(전자투표) / Survey(설문조사)
    @Column(name = "type", nullable = false, length = 10)
    private String type;

    @Column(nullable = false)
    private String title;

    // Vote 전용 필드 (Survey 타입이면 null 허용)
    @Column(name = "selection_mode")
    private String selectionMode;           // single | multiple

    @Column(name = "max_selections")
    private Integer maxSelections;

    @Column(name = "is_anonymous", nullable = false)
    private Boolean isAnonymous;

    @Column(name = "result_visibility", nullable = false)
    private String resultVisibility;        // realtime | after_end

    // Vote 전용 필드 (Survey 타입이면 null 허용)
    @Column(name = "shuffle_options")
    private Boolean shuffleOptions;

    @Column(name = "require_signature", nullable = false)
    private Boolean requireSignature;

    @Column(name = "start_dt", nullable = false)
    private LocalDateTime startDt;

    @Column(name = "end_dt", nullable = false)
    private LocalDateTime endDt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reg_id", nullable = false)
    private User creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mdf_id")
    private User modifier;

    @OneToMany(mappedBy = "agenda", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<AgendaOption> options = new ArrayList<>();

    protected Agenda() {}

    // Vote 타입 안건 생성자
    public Agenda(String type, String title, LocalDateTime startDt, LocalDateTime endDt,
                  String selectionMode, Integer maxSelections, Boolean isAnonymous,
                  String resultVisibility, Boolean shuffleOptions, Boolean requireSignature,
                  User creator) {
        this.type = type;
        this.title = title;
        this.startDt = startDt;
        this.endDt = endDt;
        this.selectionMode = selectionMode;
        this.maxSelections = maxSelections;
        this.isAnonymous = isAnonymous;
        this.resultVisibility = resultVisibility;
        this.shuffleOptions = shuffleOptions;
        this.requireSignature = requireSignature;
        this.creator = creator;
        initRegDt();
    }

    // Survey 타입 안건 생성자 (selectionMode, shuffleOptions 불필요)
    public Agenda(String type, String title, LocalDateTime startDt, LocalDateTime endDt,
                  Boolean isAnonymous, String resultVisibility, Boolean requireSignature,
                  User creator) {
        this.type = type;
        this.title = title;
        this.startDt = startDt;
        this.endDt = endDt;
        this.isAnonymous = isAnonymous;
        this.resultVisibility = resultVisibility;
        this.requireSignature = requireSignature;
        this.creator = creator;
        initRegDt();
    }

    public void addOption(String content, int sortOrder) {
        this.options.add(new AgendaOption(this, content, sortOrder));
    }

    // 안건 수정 (시작 전에만 허용)
    public void update(String title, LocalDateTime startDt, LocalDateTime endDt,
                       String selectionMode, Integer maxSelections, Boolean isAnonymous,
                       String resultVisibility, Boolean shuffleOptions, Boolean requireSignature,
                       User modifier) {
        this.title = title;
        this.startDt = startDt;
        this.endDt = endDt;
        this.selectionMode = selectionMode;
        this.maxSelections = maxSelections;
        this.isAnonymous = isAnonymous;
        this.resultVisibility = resultVisibility;
        this.shuffleOptions = shuffleOptions;
        this.requireSignature = requireSignature;
        this.modifier = modifier;
    }

    // 선택지 전체 초기화 (수정 시 재등록)
    public void clearOptions() {
        this.options.clear();
    }

    public Long getId() { return id; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getSelectionMode() { return selectionMode; }
    public Integer getMaxSelections() { return maxSelections; }
    public Boolean getIsAnonymous() { return isAnonymous; }
    public String getResultVisibility() { return resultVisibility; }
    public Boolean getShuffleOptions() { return shuffleOptions; }
    public Boolean getRequireSignature() { return requireSignature; }
    public LocalDateTime getStartDt() { return startDt; }
    public LocalDateTime getEndDt() { return endDt; }
    public User getCreator() { return creator; }
    public User getModifier() { return modifier; }
    public List<AgendaOption> getOptions() { return options; }
}
