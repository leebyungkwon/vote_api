package com.company.evote.auth;

import com.company.evote.common.exception.BusinessException;
import com.company.evote.common.exception.ErrorCode;
import com.company.evote.domain.user.User;
import com.company.evote.domain.user.UserRepository;
import com.company.evote.security.jwt.JwtTokenProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// 개발/테스트 전용: 계정 전환용 JWT 발급 컨트롤러
@RestController
@RequestMapping("/api/v1/auth/dev")
public class DevAuthController {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public DevAuthController(UserRepository userRepository, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    // 테스트용 계정 전환: 해당 userId의 JWT 발급
    @PostMapping("/switch")
    public ResponseEntity<Map<String, String>> switchUser(@RequestParam Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        String token = jwtTokenProvider.createToken(user.getId(), user.getEmail(), user.getRoleKey());
        return ResponseEntity.ok(Map.of("token", token));
    }
}
