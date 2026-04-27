package com.aiteacher.server.user.infrastructure.sms;

import org.springframework.stereotype.Component;

@Component
public class MockSmsCodeSender implements SmsCodeSender {

    private final SmsProperties smsProperties;

    public MockSmsCodeSender(SmsProperties smsProperties) {
        this.smsProperties = smsProperties;
    }

    @Override
    public SmsProvider provider() {
        return SmsProvider.MOCK;
    }

    @Override
    public SmsSendResult send(SmsSendRequest request) {
        return SmsSendResult.builder()
                .provider(SmsProvider.MOCK)
                .debugCode(smsProperties.getMock().isReturnDebugCode() ? request.getCode() : null)
                .build();
    }
}
