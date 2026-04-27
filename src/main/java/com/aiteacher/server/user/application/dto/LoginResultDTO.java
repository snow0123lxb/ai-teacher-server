package com.aiteacher.server.user.application.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResultDTO {

    private String token;
    private UserProfileDTO userInfo;
}
