package com.company.evote.domain.agenda;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AgendaRepository extends JpaRepository<Agenda, Long> {

    // 내가 생성한 안건
    List<Agenda> findByCreatorIdOrderByRegDtDesc(Long creatorId);

    // 내가 생성했거나 참여자로 초대된 안건 (통합 조회)
    @Query("SELECT DISTINCT a FROM Agenda a " +
           "LEFT JOIN a.options " +
           "LEFT JOIN Participant p ON p.agenda = a " +
           "WHERE a.creator.id = :userId OR p.user.id = :userId " +
           "ORDER BY a.regDt DESC")
    List<Agenda> findAllRelatedToUser(@Param("userId") Long userId);
}
