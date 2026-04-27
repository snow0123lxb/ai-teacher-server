package com.aiteacher.server.user.domain.repository;

import com.aiteacher.server.user.domain.model.User;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findByPhone(String phone);

    Optional<User> findByUserId(String userId);

    Optional<User> findById(Long id);

    Long save(User user);

    void update(User user);
}
