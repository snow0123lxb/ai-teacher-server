package com.aiteacher.server.user.domain.model;

import com.aiteacher.server.common.exception.BusinessException;
import java.util.Arrays;
import lombok.Getter;

@Getter
public enum SmsCodeBusinessType {
    REGISTER("REGISTER", "用户注册"),
    LOGIN("LOGIN", "用户登录");

    private final String code;
    private final String desc;

    SmsCodeBusinessType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static SmsCodeBusinessType of(String code) {
        return Arrays.stream(values())
                .filter(item -> item.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new BusinessException("SMS_BIZ_TYPE_INVALID", "短信业务类型不合法"));
    }
}
