package com.aiteacher.server.user.infrastructure.sms;

import com.aiteacher.server.common.exception.BusinessException;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SmsCodeSenderRouter {

    private final List<SmsCodeSender> senders;
    private final SmsProperties smsProperties;

    public SmsCodeSenderRouter(List<SmsCodeSender> senders, SmsProperties smsProperties) {
        this.senders = senders;
        this.smsProperties = smsProperties;
    }

    public SmsSendResult send(SmsSendRequest request) {
        SmsProvider provider = SmsProvider.of(smsProperties.getProvider());
        return senders.stream()
                .filter(sender -> sender.provider() == provider)
                .findFirst()
                .orElseThrow(() -> new BusinessException("SMS_PROVIDER_UNSUPPORTED", "未找到可用的短信发送实现"))
                .send(request);
    }

    public SmsProvider currentProvider() {
        return SmsProvider.of(smsProperties.getProvider());
    }
}
