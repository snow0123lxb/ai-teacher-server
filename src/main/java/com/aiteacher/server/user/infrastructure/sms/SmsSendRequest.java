package com.aiteacher.server.user.infrastructure.sms;

import com.aiteacher.server.user.domain.model.SmsCodeBusinessType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SmsSendRequest {

    private String phone;
    private String code;
    private SmsCodeBusinessType businessType;
}
