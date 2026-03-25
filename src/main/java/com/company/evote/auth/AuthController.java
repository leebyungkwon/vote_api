package com.company.evote.auth;

import com.company.evote.common.exception.BusinessException;
import com.company.evote.common.exception.ErrorCode;
import com.company.evote.domain.user.Role;
import com.company.evote.domain.user.User;
import com.company.evote.domain.user.UserRepository;
import com.company.evote.security.jwt.JwtTokenProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.regex.Pattern;

// 이메일/비밀번호 인증 컨트롤러
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          JwtTokenProvider jwtTokenProvider,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    // 회원가입 요청 DTO
    public record SignupRequest(
            @NotBlank String name,
            @NotBlank String nickname,
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    // 로그인 요청 DTO
    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    // 닉네임 허용 패턴 (한글/영문/숫자만)
    private static final Pattern NICKNAME_PATTERN = Pattern.compile("^[가-힣a-zA-Z0-9]+$");
    // 이메일 정밀 검증 패턴
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    // 비밀번호 복잡도 패턴
    private static final Pattern PASSWORD_LETTER = Pattern.compile("[a-zA-Z]");
    private static final Pattern PASSWORD_NUMBER = Pattern.compile("[0-9]");
    private static final Pattern PASSWORD_SPECIAL = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");

    // 회원가입
    @PostMapping("/signup")
    public ResponseEntity<Map<String, String>> signup(@Valid @RequestBody SignupRequest request) {
        // 입력값 트리밍 및 정규화
        String trimmedName = request.name().trim();
        String trimmedNickname = request.nickname().trim();
        String normalizedEmail = request.email().trim().toLowerCase();
        String password = request.password();

        // 이름 검증
        if (trimmedName.length() < 2 || trimmedName.length() > 20) {
            throw new BusinessException(ErrorCode.INVALID_NAME_LENGTH);
        }

        // 닉네임 검증
        if (trimmedNickname.length() < 2 || trimmedNickname.length() > 20) {
            throw new BusinessException(ErrorCode.INVALID_NICKNAME_LENGTH);
        }
        if (!NICKNAME_PATTERN.matcher(trimmedNickname).matches()) {
            throw new BusinessException(ErrorCode.INVALID_NICKNAME_FORMAT);
        }

        // 이메일 정밀 검증
        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new BusinessException(ErrorCode.INVALID_EMAIL_FORMAT);
        }

        // 비밀번호 길이 검증
        if (password.length() < 8 || password.length() > 72) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD_LENGTH);
        }

        // 비밀번호 복잡도 검증
        if (!PASSWORD_LETTER.matcher(password).find()
                || !PASSWORD_NUMBER.matcher(password).find()
                || !PASSWORD_SPECIAL.matcher(password).find()) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD_COMPLEXITY);
        }

        // 이메일 중복 확인 (소문자 정규화 후)
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        // 비밀번호 암호화 후 사용자 생성
        String encodedPassword = passwordEncoder.encode(password);
        User user = new User(normalizedEmail, trimmedName, trimmedNickname,
                encodedPassword, null, Role.USER);
        userRepository.save(user);

        // JWT 발급
        String token = jwtTokenProvider.createToken(
                user.getId(), user.getEmail(), user.getRoleKey(),
                user.getName(), user.getNickname());

        return ResponseEntity.ok(Map.of("token", token));
    }

    // 로그인
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
        // 이메일 소문자 정규화
        String normalizedEmail = request.email().trim().toLowerCase();

        // 사용자 조회
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        // 비밀번호 확인
        if (user.getPassword() == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        // JWT 발급
        String token = jwtTokenProvider.createToken(
                user.getId(), user.getEmail(), user.getRoleKey(),
                user.getName(), user.getNickname());

        return ResponseEntity.ok(Map.of("token", token));
    }
}
