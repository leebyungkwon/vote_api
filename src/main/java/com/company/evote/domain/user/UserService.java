package com.company.evote.domain.user;

import com.company.evote.common.exception.BusinessException;
import com.company.evote.common.exception.ErrorCode;
import com.company.evote.domain.user.dto.UserResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 전체 사용자 목록
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        log.debug("[UserService.getAllUsers]");
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());
    }

    // 현재 로그인 사용자 정보
    @Transactional(readOnly = true)
    public UserResponse getMyProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("[UserService.getMyProfile] email={}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return UserResponse.from(user);
    }
}
