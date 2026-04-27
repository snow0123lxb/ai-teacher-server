package com.aiteacher.server.user.infrastructure.repository;

import com.aiteacher.server.common.model.Grade;
import com.aiteacher.server.user.domain.model.User;
import com.aiteacher.server.user.domain.repository.UserRepository;
import com.aiteacher.server.user.infrastructure.persistence.mapper.UserMapper;
import com.aiteacher.server.user.infrastructure.persistence.po.UserPO;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;

    @Override
    public Optional<User> findByPhone(String phone) {
        return Optional.ofNullable(userMapper.findByPhone(phone)).map(this::toDomain);
    }

    @Override
    public Optional<User> findByUserId(String userId) {
        return Optional.ofNullable(userMapper.findByUserId(userId)).map(this::toDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(userMapper.findById(id)).map(this::toDomain);
    }

    @Override
    public Long save(User user) {
        UserPO userPO = toPO(user);
        userMapper.insert(userPO);
        return userPO.getId();
    }

    @Override
    public void update(User user) {
        userMapper.update(toPO(user));
    }

    private User toDomain(UserPO po) {
        return User.builder()
                .id(po.getId())
                .phone(po.getPhone())
                .userId(po.getUserId())
                .nickname(po.getNickname())
                .avatar(po.getAvatar())
                .grade(Grade.of(po.getGrade()))
                .createdAt(po.getCreatedAt())
                .updatedAt(po.getUpdatedAt())
                .build();
    }

    private UserPO toPO(User user) {
        UserPO po = new UserPO();
        po.setId(user.getId());
        po.setPhone(user.getPhone());
        po.setUserId(user.getUserId());
        po.setNickname(user.getNickname());
        po.setAvatar(user.getAvatar());
        po.setGrade(user.getGrade().getCode());
        return po;
    }
}
