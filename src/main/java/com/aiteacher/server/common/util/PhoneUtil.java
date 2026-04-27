package com.aiteacher.server.common.util;

import com.aiteacher.server.common.exception.BusinessException;

public final class PhoneUtil {

    private PhoneUtil() {
    }

    public static void validateMainlandPhone(String phone) {
        if (phone == null || !phone.matches("^1\\d{10}$")) {
            throw new BusinessException("PHONE_INVALID", "手机号格式不正确");
        }
    }
}
