package com.gdg.textalk.domain.user.service;

import com.gdg.textalk.domain.user.domain.User;
import com.gdg.textalk.domain.user.dto.LoginRequest;
import com.gdg.textalk.domain.user.dto.UserResponse;
import com.gdg.textalk.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponse login(LoginRequest req) {
        User user = userRepository.findByNickname(req.nickname())
                .orElseGet(() -> userRepository.save(new User(req.nickname())));
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
        return UserResponse.from(user);
    }
}
