package com.aiteacher.server.user.infrastructure.persistence.po;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class UserSmsCodePO {

    private Long id;
    private String phone;
    private String code;
    private String businessType;
    private Integer used;
    private LocalDateTime expiredAt;
    private LocalDateTime createdAt;
}
