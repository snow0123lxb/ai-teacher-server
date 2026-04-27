package com.aiteacher.server.user.domain.repository;

import com.aiteacher.server.user.domain.model.UserLoginToken;
import java.util.Optional;

public interface UserLoginTokenRepository {

    void save(UserLoginToken token);

    Optional<UserLoginToken> findValidToken(String tokenValue);
}
