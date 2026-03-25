package com.company.evote.common.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    // 인증
    UNAUTHORIZED("AUTH_001", "로그인이 필요합니다.", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("AUTH_002", "해당 안건에 접근 권한이 없습니다.", HttpStatus.FORBIDDEN),
    EMAIL_ALREADY_EXISTS("AUTH_003", "이미 사용 중인 이메일입니다.", HttpStatus.CONFLICT),
    INVALID_CREDENTIALS("AUTH_004", "이메일 또는 비밀번호가 올바르지 않습니다.", HttpStatus.UNAUTHORIZED),
    INVALID_NAME_LENGTH("AUTH_005", "이름은 2~20자로 입력해주세요.", HttpStatus.BAD_REQUEST),
    INVALID_NICKNAME_LENGTH("AUTH_006", "닉네임은 2~20자로 입력해주세요.", HttpStatus.BAD_REQUEST),
    INVALID_NICKNAME_FORMAT("AUTH_007", "닉네임은 한글, 영문, 숫자만 사용할 수 있습니다.", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL_FORMAT("AUTH_008", "올바른 이메일 형식을 입력해주세요.", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD_LENGTH("AUTH_009", "비밀번호는 8~72자로 입력해주세요.", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD_COMPLEXITY("AUTH_010", "비밀번호는 영문, 숫자, 특수문자를 각 1자 이상 포함해야 합니다.", HttpStatus.BAD_REQUEST),

    // 투표/안건 공통
    INVALID_DATE_RANGE("VOTE_001", "종료일은 시작일보다 이후여야 합니다.", HttpStatus.BAD_REQUEST),
    END_DATE_PAST("VOTE_009", "마감일시가 이미 지났습니다.", HttpStatus.BAD_REQUEST),
    OPTIONS_REQUIRED("VOTE_002", "선택지를 1개 이상 입력해주세요.", HttpStatus.BAD_REQUEST),
    TITLE_REQUIRED("VOTE_003", "제목을 입력해주세요.", HttpStatus.BAD_REQUEST),
    AGENDA_NOT_FOUND("VOTE_004", "존재하지 않는 안건입니다.", HttpStatus.NOT_FOUND),
    INVALID_MAX_SELECTIONS("VOTE_005", "최대 선택 개수는 5개까지 설정 가능합니다.", HttpStatus.BAD_REQUEST),
    VOTE_PERIOD_INVALID("VOTE_006", "투표 기간이 아닙니다.", HttpStatus.BAD_REQUEST),
    ALREADY_VOTED("VOTE_007", "이미 투표에 참여하셨습니다.", HttpStatus.CONFLICT),
    VOTE_NOT_PARTICIPANT("VOTE_008", "투표 참여 권한이 없습니다.", HttpStatus.FORBIDDEN),
    AGENDA_ALREADY_STARTED("VOTE_010", "이미 시작된 안건은 수정할 수 없습니다.", HttpStatus.BAD_REQUEST),
    AGENDA_EDIT_DEADLINE("VOTE_011", "시작 1시간 전부터는 수정할 수 없습니다.", HttpStatus.BAD_REQUEST),

    // 설문조사
    QUESTIONS_REQUIRED("SURVEY_001", "질문을 1개 이상 입력해주세요.", HttpStatus.BAD_REQUEST),
    SURVEY_NOT_PARTICIPANT("SURVEY_002", "설문 참여 권한이 없습니다.", HttpStatus.FORBIDDEN),
    ALREADY_ANSWERED("SURVEY_003", "이미 설문에 참여하셨습니다.", HttpStatus.CONFLICT),
    SIGNATURE_REQUIRED("SURVEY_004", "서명이 필요합니다.", HttpStatus.BAD_REQUEST),
    INVALID_ANSWER_TYPE("SURVEY_005", "잘못된 답변 형식입니다.", HttpStatus.BAD_REQUEST),

    // 사용자
    USER_NOT_FOUND("USER_001", "사용자 정보를 찾을 수 없습니다.", HttpStatus.NOT_FOUND);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
