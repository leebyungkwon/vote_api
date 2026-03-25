package com.company.evote.domain.agenda;

import com.company.evote.domain.agenda.dto.AgendaCreateRequest;
import com.company.evote.domain.agenda.dto.AgendaResponse;
import com.company.evote.domain.agenda.dto.SurveyAnswerRequest;
import com.company.evote.domain.agenda.dto.VoteRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/agendas")
public class ApiAgendaController {

    private final AgendaService agendaService;

    public ApiAgendaController(AgendaService agendaService) {
        this.agendaService = agendaService;
    }

    // 투표 생성
    @PostMapping
    public ResponseEntity<AgendaResponse> createAgenda(@Valid @RequestBody AgendaCreateRequest request) {
        AgendaResponse response = agendaService.createAgenda(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 내가 관련된 안건 목록 조회
    @GetMapping
    public ResponseEntity<List<AgendaResponse>> getMyAgendas() {
        return ResponseEntity.ok(agendaService.getMyAgendas());
    }

    // 안건 상세 조회
    @GetMapping("/{id}")
    public ResponseEntity<AgendaResponse> getAgenda(@PathVariable Long id) {
        return ResponseEntity.ok(agendaService.getAgenda(id));
    }

    // 안건 삭제 (시작 전만 허용)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAgenda(@PathVariable Long id) {
        agendaService.deleteAgenda(id);
        return ResponseEntity.noContent().build();
    }

    // 안건 수정 (시작 전만 허용)
    @PutMapping("/{id}")
    public ResponseEntity<AgendaResponse> updateAgenda(
            @PathVariable Long id,
            @Valid @RequestBody AgendaCreateRequest request) {
        return ResponseEntity.ok(agendaService.updateAgenda(id, request));
    }

    // 투표 제출 (Vote 전용)
    @PostMapping("/{id}/vote")
    public ResponseEntity<AgendaResponse> submitVote(
            @PathVariable Long id,
            @Valid @RequestBody VoteRequest request) {
        return ResponseEntity.ok(agendaService.submitVote(id, request));
    }

    // 설문 답변 제출
    @PostMapping("/{id}/survey-answer")
    public ResponseEntity<AgendaResponse> submitSurveyAnswer(
            @PathVariable Long id,
            @Valid @RequestBody SurveyAnswerRequest request) {
        AgendaResponse response = agendaService.submitSurveyAnswer(id, request);
        return ResponseEntity.ok(response);
    }
}
