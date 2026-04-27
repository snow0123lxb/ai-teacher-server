package com.aiteacher.server.user.infrastructure.sms;

import com.aiteacher.server.common.exception.BusinessException;
import java.util.Arrays;
import lombok.Getter;

@Getter
public enum SmsProvider {
    MOCK("mock"),
    ALIYUN("aliyun"),
    TENCENT("tencent");

    private final String code;

    SmsProvider(String code) {
        this.code = code;
    }

    public static SmsProvider of(String code) {
        return Arrays.stream(values())
                .filter(item -> item.code.equalsIgnoreCase(code))
                .findFirst()
                .orElseThrow(() -> new BusinessException("SMS_PROVIDER_INVALID", "短信服务商配置不合法"));
    }
}
