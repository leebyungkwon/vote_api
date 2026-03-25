package com.company.evote.domain.agenda;

import com.company.evote.common.exception.BusinessException;
import com.company.evote.common.exception.ErrorCode;
import com.company.evote.domain.agenda.dto.AgendaCreateRequest;
import com.company.evote.domain.agenda.dto.AgendaResponse;
import com.company.evote.domain.agenda.dto.SurveyAnswerRequest;
import com.company.evote.domain.agenda.dto.SurveyQuestionDto;
import com.company.evote.domain.agenda.dto.VoteRequest;
import com.company.evote.domain.participant.Participant;
import com.company.evote.domain.participant.ParticipantRepository;
import com.company.evote.domain.participant.ParticipantStatus;
import com.company.evote.domain.survey.*;
import com.company.evote.domain.vote.VoteRecord;
import com.company.evote.domain.vote.VoteRecordRepository;
import com.company.evote.domain.user.User;
import com.company.evote.domain.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AgendaService {

    private static final Logger log = LoggerFactory.getLogger(AgendaService.class);

    @PersistenceContext
    private EntityManager entityManager;

    private final AgendaRepository agendaRepository;
    private final ParticipantRepository participantRepository;
    private final UserRepository userRepository;
    private final SurveyQuestionRepository surveyQuestionRepository;
    private final SurveyQuestionOptionRepository surveyQuestionOptionRepository;
    private final SurveyAnswerRepository surveyAnswerRepository;
    private final VoteRecordRepository voteRecordRepository;

    public AgendaService(AgendaRepository agendaRepository,
                         ParticipantRepository participantRepository,
                         UserRepository userRepository,
                         SurveyQuestionRepository surveyQuestionRepository,
                         SurveyQuestionOptionRepository surveyQuestionOptionRepository,
                         SurveyAnswerRepository surveyAnswerRepository,
                         VoteRecordRepository voteRecordRepository) {
        this.agendaRepository = agendaRepository;
        this.participantRepository = participantRepository;
        this.userRepository = userRepository;
        this.surveyQuestionRepository = surveyQuestionRepository;
        this.surveyQuestionOptionRepository = surveyQuestionOptionRepository;
        this.surveyAnswerRepository = surveyAnswerRepository;
        this.voteRecordRepository = voteRecordRepository;
    }

    // ─────────────────────────────────────────────────────────────────
    // 안건 수정 (시작 전만 허용, 생성자 본인만)
    // ─────────────────────────────────────────────────────────────────
    @Transactional
    public AgendaResponse updateAgenda(Long id, AgendaCreateRequest request) {
        User currentUser = getCurrentUser();
        Agenda agenda = agendaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.AGENDA_NOT_FOUND));

        // 생성자 본인만 수정 가능
        if (!agenda.getCreator().getId().equals(currentUser.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 시작 전 안건만 수정 가능
        if (agenda.getStartDt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.AGENDA_ALREADY_STARTED);
        }
        // 시작 1시간 전부터 수정 불가
        if (agenda.getStartDt().isBefore(LocalDateTime.now().plusHours(1))) {
            throw new BusinessException(ErrorCode.AGENDA_EDIT_DEADLINE);
        }

        // 안건 기본 정보 수정
        agenda.update(
                request.title(),
                request.startDt(),
                request.endDt(),
                request.selectionMode(),
                request.maxSelections(),
                request.isAnonymous(),
                request.resultVisibility(),
                request.shuffleOptions(),
                request.requireSignature(),
                currentUser
        );

        // 선택지 재등록 (기존 삭제 후 flush → 새로 추가)
        agenda.clearOptions();
        entityManager.flush();
        if (request.options() != null) {
            for (int i = 0; i < request.options().size(); i++) {
                agenda.addOption(request.options().get(i), i);
            }
        }

        // 참여자 재등록 (벌크 DELETE 후 새로 추가)
        participantRepository.deleteByAgendaId(id);
        if (request.targetUserIds() != null) {
            for (Long userId : request.targetUserIds()) {
                userRepository.findById(userId).ifPresent(user -> {
                    participantRepository.save(new Participant(agenda, user));
                });
            }
        }

        return getAgenda(id);
    }

    // ─────────────────────────────────────────────────────────────────
    // 안건 삭제 (시작 전만 허용, 생성자 본인만)
    // ─────────────────────────────────────────────────────────────────
    @Transactional
    public void deleteAgenda(Long id) {
        User currentUser = getCurrentUser();
        Agenda agenda = agendaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.AGENDA_NOT_FOUND));

        // 생성자 본인만 삭제 가능
        if (!agenda.getCreator().getId().equals(currentUser.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 시작 전 안건만 삭제 가능
        if (agenda.getStartDt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.AGENDA_ALREADY_STARTED);
        }
        // 시작 1시간 전부터 삭제 불가
        if (agenda.getStartDt().isBefore(LocalDateTime.now().plusHours(1))) {
            throw new BusinessException(ErrorCode.AGENDA_EDIT_DEADLINE);
        }

        // 참여자 먼저 삭제 후 안건 삭제
        participantRepository.deleteByAgendaId(id);
        agendaRepository.delete(agenda);
    }

    // ─────────────────────────────────────────────────────────────────
    // 안건 생성 (Vote / Survey 통합)
    // ─────────────────────────────────────────────────────────────────
    @Transactional
    public AgendaResponse createAgenda(AgendaCreateRequest request) {
        log.info("[AgendaService.createAgenda] type={}, title={}", request.type(), request.title());

        // 1. 현재 로그인 사용자 조회
        User creator = getCurrentUser();

        // 2. 유효성 검증
        validateCreateRequest(request);

        // 3. Agenda 생성 (type에 따라 다른 생성자 사용)
        Agenda agenda;
        if ("Survey".equals(request.type())) {
            agenda = new Agenda(
                    request.type(),
                    request.title(),
                    request.startDt(),
                    request.endDt(),
                    request.isAnonymous(),
                    request.resultVisibility(),
                    request.requireSignature(),
                    creator);
        } else {
            // Vote 타입 (기본값)
            agenda = new Agenda(
                    request.type() != null ? request.type() : "Vote",
                    request.title(),
                    request.startDt(),
                    request.endDt(),
                    request.selectionMode(),
                    request.maxSelections(),
                    request.isAnonymous(),
                    request.resultVisibility(),
                    request.shuffleOptions() != null ? request.shuffleOptions() : false,
                    request.requireSignature(),
                    creator);

            // 4a. Vote 선택지 추가
            List<String> options = request.options();
            for (int i = 0; i < options.size(); i++) {
                agenda.addOption(options.get(i), i);
            }
        }

        // 5. 안건 저장 (Cascade로 agenda_options 함께 저장)
        Agenda saved = agendaRepository.save(agenda);
        log.info("[AgendaService.createAgenda] saved agendaId={}", saved.getId());

        // 4b. Survey 질문 저장
        List<SurveyQuestionDto> questionDtos = new ArrayList<>();
        if ("Survey".equals(request.type()) && request.questions() != null) {
            for (AgendaCreateRequest.QuestionDto qDto : request.questions()) {
                SurveyQuestion question = new SurveyQuestion(
                        saved, qDto.type(), qDto.title(), qDto.sortOrder());

                // 객관식 선택지 추가
                if ("single".equals(qDto.type()) && qDto.options() != null) {
                    for (int i = 0; i < qDto.options().size(); i++) {
                        question.addOption(qDto.options().get(i), i);
                    }
                }

                SurveyQuestion savedQ = surveyQuestionRepository.save(question);
                questionDtos.add(SurveyQuestionDto.of(savedQ));
            }
        }

        // 6. 참여자 등록
        List<Participant> participants = new ArrayList<>();
        if (request.targetUserIds() != null && !request.targetUserIds().isEmpty()) {
            participants = request.targetUserIds().stream()
                    .map(userId -> userRepository.findById(userId).orElse(null))
                    .filter(user -> {
                        if (user == null) {
                            log.warn("[AgendaService.createAgenda] 존재하지 않는 userId 건너뜀");
                            return false;
                        }
                        return true;
                    })
                    .map(user -> participantRepository.save(new Participant(saved, user)))
                    .collect(Collectors.toList());
        }

        log.info("[AgendaService.createAgenda] 완료 agendaId={}, participants={}", saved.getId(), participants.size());

        // Survey는 questions 포함, Vote는 null
        if ("Survey".equals(request.type())) {
            return AgendaResponse.of(saved, participants, creator.getId(), questionDtos, null, null);
        }
        return AgendaResponse.of(saved, participants, creator.getId());
    }

    // ─────────────────────────────────────────────────────────────────
    // 내가 관련된 안건 목록 조회 (생성 + 초대 통합)
    // ─────────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<AgendaResponse> getMyAgendas() {
        User currentUser = getCurrentUser();
        log.debug("[AgendaService.getMyAgendas] userId={}", currentUser.getId());

        List<Agenda> agendas = agendaRepository.findAllRelatedToUser(currentUser.getId());

        return agendas.stream()
                .map(agenda -> {
                    List<Participant> participants = participantRepository.findByAgendaId(agenda.getId());
                    return AgendaResponse.of(agenda, participants, currentUser.getId());
                })
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────
    // 안건 상세 조회 (Survey이면 questions + surveyStats 포함)
    // ─────────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public AgendaResponse getAgenda(Long agendaId) {
        User currentUser = getCurrentUser();

        Agenda agenda = agendaRepository.findById(agendaId)
                .orElseThrow(() -> new BusinessException(ErrorCode.AGENDA_NOT_FOUND));

        // 접근 권한 확인: 생성자이거나 참여자여야 함
        boolean isCreator = agenda.getCreator().getId().equals(currentUser.getId());
        boolean isParticipant = participantRepository.existsByAgendaIdAndUserId(agendaId, currentUser.getId());

        if (!isCreator && !isParticipant) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        List<Participant> participants = participantRepository.findByAgendaId(agendaId);

        // Survey 타입이면 질문 목록 + 통계 포함
        if ("Survey".equals(agenda.getType())) {
            List<SurveyQuestion> questions =
                    surveyQuestionRepository.findByAgendaIdOrderBySortOrderAsc(agendaId);
            List<SurveyQuestionDto> questionDtos = questions.stream()
                    .map(SurveyQuestionDto::of)
                    .collect(Collectors.toList());

            // 통계 공개 여부: 생성자이거나 realtime이거나 종료 후면 공개
            boolean showStats = isCreator
                    || "realtime".equals(agenda.getResultVisibility())
                    || LocalDateTime.now().isAfter(agenda.getEndDt());

            Map<String, Object> surveyStats = showStats
                    ? buildSurveyStats(agendaId, questions)
                    : null;

            return AgendaResponse.of(agenda, participants, currentUser.getId(), questionDtos, surveyStats, null);
        }

        // Vote 타입: 결과 공개 여부 확인 후 집계
        boolean showResults = isCreator
                || "realtime".equals(agenda.getResultVisibility())
                || LocalDateTime.now().isAfter(agenda.getEndDt());

        Map<String, Integer> results = showResults
                ? buildVoteResults(agendaId, agenda.getOptions())
                : null;

        // 기명 투표이고 생성자인 경우 선택지별 투표자 목록 포함
        Map<String, List<AgendaResponse.VoterInfo>> optionVoters =
                (showResults && isCreator && Boolean.FALSE.equals(agenda.getIsAnonymous()))
                        ? buildOptionVoters(agendaId, agenda.getOptions())
                        : null;

        return AgendaResponse.of(agenda, participants, currentUser.getId(), null, null, results, optionVoters);
    }

    // ─────────────────────────────────────────────────────────────────
    // 투표 제출 (Vote 전용)
    // ─────────────────────────────────────────────────────────────────
    @Transactional
    public AgendaResponse submitVote(Long agendaId, VoteRequest request) {
        log.info("[AgendaService.submitVote] agendaId={}", agendaId);

        // 1. 현재 사용자 조회
        User currentUser = getCurrentUser();

        // 2. 안건 조회
        Agenda agenda = agendaRepository.findById(agendaId)
                .orElseThrow(() -> new BusinessException(ErrorCode.AGENDA_NOT_FOUND));

        // 3. Vote 타입 확인
        if (!"Vote".equals(agenda.getType())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 4. 참여자 확인
        Participant participant = participantRepository.findByAgendaIdAndUserId(agendaId, currentUser.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.VOTE_NOT_PARTICIPANT));

        // 5. 중복 투표 확인
        if (participant.getStatus() == ParticipantStatus.VOTED) {
            throw new BusinessException(ErrorCode.ALREADY_VOTED);
        }

        // 6. 투표 기간 확인
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(agenda.getStartDt()) || now.isAfter(agenda.getEndDt())) {
            throw new BusinessException(ErrorCode.VOTE_PERIOD_INVALID);
        }

        // 7. 서명 필수 여부 확인
        if (Boolean.TRUE.equals(agenda.getRequireSignature())
                && !StringUtils.hasText(request.signature())) {
            throw new BusinessException(ErrorCode.SIGNATURE_REQUIRED);
        }

        // 8. 선택지 검증 및 투표 기록 저장
        List<AgendaOption> agendaOptions = agenda.getOptions();
        for (String selectedContent : request.selectedOptions()) {
            AgendaOption matched = agendaOptions.stream()
                    .filter(o -> o.getContent().equals(selectedContent))
                    .findFirst()
                    .orElse(null);

            if (matched == null) {
                log.warn("[AgendaService.submitVote] 존재하지 않는 선택지: {}", selectedContent);
                continue;
            }

            voteRecordRepository.save(new VoteRecord(agenda, matched, currentUser, request.signature()));
        }

        // 9. 참여자 상태 업데이트 (VOTED)
        participant.markAsVoted(request.signature());
        participantRepository.save(participant);

        // 10. 업데이트된 응답 반환 (results 포함)
        List<Participant> participants = participantRepository.findByAgendaId(agendaId);
        Map<String, Integer> results = buildVoteResults(agendaId, agendaOptions);

        // 기명 투표이면 선택지별 투표자 목록 포함
        Map<String, List<AgendaResponse.VoterInfo>> optionVoters =
                Boolean.FALSE.equals(agenda.getIsAnonymous())
                        ? buildOptionVoters(agendaId, agendaOptions)
                        : null;

        log.info("[AgendaService.submitVote] 완료 agendaId={}, userId={}", agendaId, currentUser.getId());
        return AgendaResponse.of(agenda, participants, currentUser.getId(), null, null, results, optionVoters);
    }

    // ─────────────────────────────────────────────────────────────────
    // 설문 답변 제출 (Survey 전용)
    // ─────────────────────────────────────────────────────────────────
    @Transactional
    public AgendaResponse submitSurveyAnswer(Long agendaId, SurveyAnswerRequest request) {
        log.info("[AgendaService.submitSurveyAnswer] agendaId={}", agendaId);

        // 1. 현재 사용자 조회
        User currentUser = getCurrentUser();

        // 2. 안건 조회
        Agenda agenda = agendaRepository.findById(agendaId)
                .orElseThrow(() -> new BusinessException(ErrorCode.AGENDA_NOT_FOUND));

        // 3. Survey 타입 확인
        if (!"Survey".equals(agenda.getType())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 4. 참여자 확인
        Participant participant = participantRepository.findByAgendaIdAndUserId(agendaId, currentUser.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SURVEY_NOT_PARTICIPANT));

        // 5. 중복 답변 확인
        if (participant.getStatus() == ParticipantStatus.VOTED) {
            throw new BusinessException(ErrorCode.ALREADY_ANSWERED);
        }

        // 6. 설문 기간 확인
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(agenda.getStartDt()) || now.isAfter(agenda.getEndDt())) {
            throw new BusinessException(ErrorCode.VOTE_PERIOD_INVALID);
        }

        // 7. 서명 필수 여부 확인
        if (Boolean.TRUE.equals(agenda.getRequireSignature())
                && !StringUtils.hasText(request.signature())) {
            throw new BusinessException(ErrorCode.SIGNATURE_REQUIRED);
        }

        // 8. 질문 목록 조회
        List<SurveyQuestion> questions =
                surveyQuestionRepository.findByAgendaIdOrderBySortOrderAsc(agendaId);

        // 9. 답변 저장 (질문별로 처리)
        for (SurveyQuestion question : questions) {
            Object answerValue = request.answers().get(question.getId());
            if (answerValue == null) continue; // 미답변 허용

            SurveyAnswer answer = buildAnswer(agenda, question, currentUser, answerValue);
            if (answer != null) {
                surveyAnswerRepository.save(answer);
            }
        }

        // 10. 참여자 상태 업데이트 (VOTED + 서명 저장)
        participant.markAsVoted(request.signature());
        participantRepository.save(participant);

        // 11. 업데이트된 응답 반환
        List<Participant> participants = participantRepository.findByAgendaId(agendaId);
        List<SurveyQuestionDto> questionDtos = questions.stream()
                .map(SurveyQuestionDto::of)
                .collect(Collectors.toList());
        Map<String, Object> surveyStats = buildSurveyStats(agendaId, questions);

        log.info("[AgendaService.submitSurveyAnswer] 완료 agendaId={}, userId={}", agendaId, currentUser.getId());
        return AgendaResponse.of(agenda, participants, currentUser.getId(), questionDtos, surveyStats, null);
    }

    // ─────────────────────────────────────────────────────────────────
    // 내부 유틸: 투표 결과 집계 (선택지별 득표수)
    // ─────────────────────────────────────────────────────────────────
    private Map<String, Integer> buildVoteResults(Long agendaId, List<AgendaOption> options) {
        List<VoteRecord> allVotes = voteRecordRepository.findByAgendaId(agendaId);
        Map<String, Integer> results = new LinkedHashMap<>();
        for (AgendaOption opt : options) {
            int count = (int) allVotes.stream()
                    .filter(v -> v.getOption().getId().equals(opt.getId()))
                    .count();
            results.put(opt.getContent(), count);
        }
        return results;
    }

    // ─────────────────────────────────────────────────────────────────
    // 내부 유틸: 기명 투표 선택지별 투표자 목록 조회
    // ─────────────────────────────────────────────────────────────────
    private Map<String, List<AgendaResponse.VoterInfo>> buildOptionVoters(Long agendaId, List<AgendaOption> options) {
        List<VoteRecord> allVotes = voteRecordRepository.findByAgendaId(agendaId);
        Map<String, List<AgendaResponse.VoterInfo>> optionVoters = new LinkedHashMap<>();
        for (AgendaOption opt : options) {
            List<AgendaResponse.VoterInfo> voters = allVotes.stream()
                    .filter(v -> v.getOption().getId().equals(opt.getId()))
                    .map(v -> new AgendaResponse.VoterInfo(v.getUser().getId(), v.getSignature()))
                    .collect(Collectors.toList());
            optionVoters.put(opt.getContent(), voters);
        }
        return optionVoters;
    }

    // ─────────────────────────────────────────────────────────────────
    // 내부 유틸: 답변 엔티티 생성
    // ─────────────────────────────────────────────────────────────────
    private SurveyAnswer buildAnswer(Agenda agenda, SurveyQuestion question, User user, Object answerValue) {
        switch (question.getQuestionType()) {
            case "single" -> {
                // FE에서 optionIndex(0-based) 전송 → sort_order 순서로 매핑
                int optionIndex;
                try {
                    optionIndex = ((Number) answerValue).intValue();
                } catch (ClassCastException e) {
                    throw new BusinessException(ErrorCode.INVALID_ANSWER_TYPE);
                }
                List<SurveyQuestionOption> options =
                        surveyQuestionOptionRepository.findByQuestionIdOrderBySortOrderAsc(question.getId());
                if (optionIndex < 0 || optionIndex >= options.size()) {
                    log.warn("[buildAnswer] 잘못된 optionIndex={}, questionId={}", optionIndex, question.getId());
                    return null;
                }
                return new SurveyAnswer(agenda, question, user, options.get(optionIndex), null, null);
            }
            case "star" -> {
                int score;
                try {
                    score = ((Number) answerValue).intValue();
                } catch (ClassCastException e) {
                    throw new BusinessException(ErrorCode.INVALID_ANSWER_TYPE);
                }
                if (score < 1 || score > 5) {
                    log.warn("[buildAnswer] 별점 범위 초과 score={}, questionId={}", score, question.getId());
                    return null;
                }
                return new SurveyAnswer(agenda, question, user, null, score, null);
            }
            case "text" -> {
                String text = answerValue.toString().trim();
                if (text.isEmpty()) return null;
                return new SurveyAnswer(agenda, question, user, null, null, text);
            }
            default -> {
                log.warn("[buildAnswer] 알 수 없는 questionType={}", question.getQuestionType());
                return null;
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // 내부 유틸: 설문 통계 집계
    // ─────────────────────────────────────────────────────────────────
    private Map<String, Object> buildSurveyStats(Long agendaId, List<SurveyQuestion> questions) {
        // 전체 답변을 한 번만 조회 후 질문별로 필터링
        List<SurveyAnswer> allAnswers = surveyAnswerRepository.findByAgendaId(agendaId);
        Map<String, Object> stats = new LinkedHashMap<>();

        for (SurveyQuestion q : questions) {
            List<SurveyAnswer> qAnswers = allAnswers.stream()
                    .filter(a -> a.getQuestion().getId().equals(q.getId()))
                    .collect(Collectors.toList());

            Map<String, Object> qStat = new LinkedHashMap<>();
            qStat.put("type", q.getQuestionType());

            switch (q.getQuestionType()) {
                case "single" -> {
                    List<SurveyQuestionOption> options =
                            surveyQuestionOptionRepository.findByQuestionIdOrderBySortOrderAsc(q.getId());
                    int[] counts = new int[options.size()];
                    for (SurveyAnswer a : qAnswers) {
                        if (a.getOption() != null) {
                            for (int i = 0; i < options.size(); i++) {
                                if (options.get(i).getId().equals(a.getOption().getId())) {
                                    counts[i]++;
                                    break;
                                }
                            }
                        }
                    }
                    List<Integer> countsList = new ArrayList<>();
                    for (int c : counts) countsList.add(c);
                    qStat.put("counts", countsList);
                    qStat.put("total", qAnswers.size());
                }
                case "star" -> {
                    List<SurveyAnswer> scored = qAnswers.stream()
                            .filter(a -> a.getScore() != null)
                            .collect(Collectors.toList());
                    int sum = scored.stream().mapToInt(SurveyAnswer::getScore).sum();
                    int count = scored.size();
                    double avg = count > 0
                            ? Math.round((double) sum / count * 100.0) / 100.0
                            : 0.0;
                    qStat.put("sum", sum);
                    qStat.put("count", count);
                    qStat.put("avg", avg);
                }
                case "text" -> {
                    List<String> responses = qAnswers.stream()
                            .filter(a -> a.getAnswerText() != null)
                            .map(SurveyAnswer::getAnswerText)
                            .collect(Collectors.toList());
                    qStat.put("count", responses.size());
                    qStat.put("responses", responses);
                }
            }

            stats.put(q.getId().toString(), qStat);
        }

        return stats;
    }

    // ─────────────────────────────────────────────────────────────────
    // 내부 유틸: 현재 로그인 사용자 조회
    // ─────────────────────────────────────────────────────────────────
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
    }

    // ─────────────────────────────────────────────────────────────────
    // 내부 유틸: 안건 생성 요청 유효성 검증
    // ─────────────────────────────────────────────────────────────────
    private void validateCreateRequest(AgendaCreateRequest request) {
        if (!StringUtils.hasText(request.title())) {
            throw new BusinessException(ErrorCode.TITLE_REQUIRED);
        }
        if (request.startDt() != null && request.endDt() != null
                && !request.endDt().isAfter(request.startDt())) {
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }
        // 마감일시가 현재보다 과거인 경우 등록 불가
        if (request.endDt() != null && request.endDt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.END_DATE_PAST);
        }

        if ("Vote".equals(request.type())) {
            // Vote: options 필수
            if (request.options() == null || request.options().isEmpty()) {
                throw new BusinessException(ErrorCode.OPTIONS_REQUIRED);
            }
            // 복수 선택 시 maxSelections 범위 검증
            if ("multiple".equals(request.selectionMode())) {
                if (request.maxSelections() == null
                        || request.maxSelections() < 2
                        || request.maxSelections() > 5) {
                    throw new BusinessException(ErrorCode.INVALID_MAX_SELECTIONS);
                }
            }
        } else if ("Survey".equals(request.type())) {
            // Survey: questions 필수
            if (request.questions() == null || request.questions().isEmpty()) {
                throw new BusinessException(ErrorCode.QUESTIONS_REQUIRED);
            }
        }
    }
}
