package com.aiteacher.server.user.infrastructure.sms;

public interface SmsCodeSender {

    SmsProvider provider();

    SmsSendResult send(SmsSendRequest request);
}
