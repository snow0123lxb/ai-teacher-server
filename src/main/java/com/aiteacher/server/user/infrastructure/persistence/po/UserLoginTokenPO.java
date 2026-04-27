package com.aiteacher.server.user.infrastructure.persistence.po;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class UserLoginTokenPO {

    private Long id;
    private Long userId;
    private String token;
    private LocalDateTime expiredAt;
    private LocalDateTime createdAt;
}
