package com.aiteacher.server.user.domain.service;

import com.aiteacher.server.common.exception.BusinessException;
import com.aiteacher.server.user.domain.model.User;
import com.aiteacher.server.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDomainService {

    private final UserRepository userRepository;

    public void ensurePhoneNotRegistered(String phone) {
        if (userRepository.findByPhone(phone).isPresent()) {
            throw new BusinessException("USER_EXISTS", "该手机号已注册");
        }
    }

    public void ensureUserIdAvailable(String userId, Long currentUserId) {
        if (userId == null || userId.isBlank()) {
            return;
        }
        userRepository.findByUserId(userId)
                .filter(user -> !user.getId().equals(currentUserId))
                .ifPresent(user -> {
                    throw new BusinessException("USER_ID_EXISTS", "用户ID已存在");
                });
    }
}
