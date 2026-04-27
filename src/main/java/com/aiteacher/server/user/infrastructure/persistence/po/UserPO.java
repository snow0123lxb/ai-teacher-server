package com.aiteacher.server.user.infrastructure.persistence.po;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class UserPO {

    private Long id;
    private String phone;
    private String userId;
    private String nickname;
    private String avatar;
    private String grade;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
