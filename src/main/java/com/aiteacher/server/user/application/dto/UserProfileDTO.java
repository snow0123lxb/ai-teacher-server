package com.aiteacher.server.user.application.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserProfileDTO {

    private String avatar;
    private String nickname;
    private String userId;
    private String gradeCode;
    private String gradeName;
    private String phone;
}
