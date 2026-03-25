package com.company.evote.domain.vote;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VoteRecordRepository extends JpaRepository<VoteRecord, Long> {

    // 안건의 전체 투표 기록 조회 (결과 집계용)
    List<VoteRecord> findByAgendaId(Long agendaId);
}
