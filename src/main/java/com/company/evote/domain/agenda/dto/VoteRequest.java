package com.company.evote.domain.agenda.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record VoteRequest(
        @NotNull List<String> selectedOptions,  // 선택한 선택지 content 목록
        String signature                         // 기명 투표 시 서명 (선택)
) {}
