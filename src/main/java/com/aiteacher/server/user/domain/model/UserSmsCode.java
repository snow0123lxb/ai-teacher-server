package com.aiteacher.server.user.domain.model;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserSmsCode {

    private Long id;
    private String phone;
    private String code;
    private SmsCodeBusinessType businessType;
    private Integer used;
    private LocalDateTime expiredAt;
}
