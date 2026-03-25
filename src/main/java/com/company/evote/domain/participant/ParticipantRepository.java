package com.company.evote.domain.participant;

import com.company.evote.domain.agenda.Agenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    List<Participant> findByAgenda(Agenda agenda);

    List<Participant> findByAgendaId(Long agendaId);

    List<Participant> findByUserId(Long userId);

    boolean existsByAgendaIdAndUserId(Long agendaId, Long userId);

    // 안건 + 사용자 기준 단건 조회 (투표/설문 제출 처리용)
    Optional<Participant> findByAgendaIdAndUserId(Long agendaId, Long userId);

    // 안건의 참여자 전체 삭제 (수정 시 재등록용, 벌크 DELETE로 즉시 반영)
    @Modifying
    @Query("DELETE FROM Participant p WHERE p.agenda.id = :agendaId")
    void deleteByAgendaId(@Param("agendaId") Long agendaId);
}
