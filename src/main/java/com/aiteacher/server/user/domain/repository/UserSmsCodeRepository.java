package com.aiteacher.server.user.domain.repository;

import com.aiteacher.server.user.domain.model.SmsCodeBusinessType;
import com.aiteacher.server.user.domain.model.UserSmsCode;

public interface UserSmsCodeRepository {

    void save(UserSmsCode userSmsCode);

    boolean verifyAndConsume(String phone, String code, SmsCodeBusinessType businessType);
}
