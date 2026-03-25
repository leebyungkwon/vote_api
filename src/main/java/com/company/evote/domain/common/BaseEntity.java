package com.company.evote.domain.common;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;

@MappedSuperclass
public abstract class BaseEntity {

    @Column(name = "reg_dt", nullable = false, updatable = false)
    private LocalDateTime regDt;

    @Column(name = "mdf_dt")
    private LocalDateTime mdfDt;

    protected void initRegDt() {
        this.regDt = LocalDateTime.now();
    }

    protected void updateMdfDt() {
        this.mdfDt = LocalDateTime.now();
    }

    public LocalDateTime getRegDt() { return regDt; }
    public LocalDateTime getMdfDt() { return mdfDt; }
}
