package com.aiteacher.server.user.infrastructure.repository;

import com.aiteacher.server.user.domain.model.UserLoginToken;
import com.aiteacher.server.user.domain.repository.UserLoginTokenRepository;
import com.aiteacher.server.user.infrastructure.persistence.mapper.UserLoginTokenMapper;
import com.aiteacher.server.user.infrastructure.persistence.po.UserLoginTokenPO;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserLoginTokenRepositoryImpl implements UserLoginTokenRepository {

    private final UserLoginTokenMapper userLoginTokenMapper;

    @Override
    public void save(UserLoginToken token) {
        UserLoginTokenPO po = new UserLoginTokenPO();
        po.setUserId(token.getUserId());
        po.setToken(token.getToken());
        po.setExpiredAt(token.getExpiredAt());
        userLoginTokenMapper.insert(po);
    }

    @Override
    public Optional<UserLoginToken> findValidToken(String tokenValue) {
        return Optional.ofNullable(userLoginTokenMapper.findValidToken(tokenValue))
                .map(po -> UserLoginToken.builder()
                        .id(po.getId())
                        .userId(po.getUserId())
                        .token(po.getToken())
                        .expiredAt(po.getExpiredAt())
                        .build());
    }
}
