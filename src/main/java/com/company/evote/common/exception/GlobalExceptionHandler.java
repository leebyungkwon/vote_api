package com.company.evote.common.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessException(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();
        log.warn("[BusinessException] code={}, message={}", errorCode.getCode(), errorCode.getMessage());
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(Map.of(
                        "code", errorCode.getCode(),
                        "message", errorCode.getMessage(),
                        "timestamp", LocalDateTime.now().toString()
                ));
    }

    // @Valid 검증 실패 시 (DTO의 @NotBlank, @Email 등)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> {
                    String field = error.getField();
                    return switch (field) {
                        case "name" -> "이름을 입력해주세요.";
                        case "nickname" -> "닉네임을 입력해주세요.";
                        case "email" -> "올바른 이메일을 입력해주세요.";
                        case "password" -> "비밀번호를 입력해주세요.";
                        default -> error.getDefaultMessage();
                    };
                })
                .orElse("입력값을 확인해주세요.");

        log.warn("[ValidationException] message={}", message);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "code", "VALIDATION_ERROR",
                        "message", message,
                        "timestamp", LocalDateTime.now().toString()
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        log.error("[UnhandledException] message={}", e.getMessage(), e);
        return ResponseEntity
                .internalServerError()
                .body(Map.of(
                        "code", "SERVER_ERROR",
                        "message", "서버 오류가 발생했습니다.",
                        "timestamp", LocalDateTime.now().toString()
                ));
    }
}
