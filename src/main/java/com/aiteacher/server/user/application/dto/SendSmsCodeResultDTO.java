package com.aiteacher.server.user.application.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SendSmsCodeResultDTO {

    private String provider;
    private String businessType;
    private Integer expireSeconds;
    private String debugCode;
}
