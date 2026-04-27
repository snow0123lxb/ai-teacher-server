package com.aiteacher.server.user.infrastructure.sms;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SmsSendResult {

    private SmsProvider provider;
    private String providerRequestId;
    private String providerBizId;
    private String debugCode;
}
