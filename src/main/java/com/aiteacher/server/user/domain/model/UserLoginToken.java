package com.aiteacher.server.user.domain.model;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserLoginToken {

    private Long id;
    private Long userId;
    private String token;
    private LocalDateTime expiredAt;
}
