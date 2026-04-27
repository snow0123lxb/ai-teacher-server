package com.aiteacher.server.user.infrastructure.repository;

import com.aiteacher.server.user.domain.model.SmsCodeBusinessType;
import com.aiteacher.server.user.domain.model.UserSmsCode;
import com.aiteacher.server.user.domain.repository.UserSmsCodeRepository;
import com.aiteacher.server.user.infrastructure.persistence.mapper.UserSmsCodeMapper;
import com.aiteacher.server.user.infrastructure.persistence.po.UserSmsCodePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserSmsCodeRepositoryImpl implements UserSmsCodeRepository {

    private final UserSmsCodeMapper userSmsCodeMapper;

    public void save(UserSmsCode userSmsCode) {
        UserSmsCodePO po = new UserSmsCodePO();
        po.setPhone(userSmsCode.getPhone());
        po.setCode(userSmsCode.getCode());
        po.setBusinessType(userSmsCode.getBusinessType().getCode());
        po.setUsed(userSmsCode.getUsed());
        po.setExpiredAt(userSmsCode.getExpiredAt());
        userSmsCodeMapper.insert(po);
    }

    @Override
    public boolean verifyAndConsume(String phone, String code, SmsCodeBusinessType businessType) {
        UserSmsCodePO smsCodePO = userSmsCodeMapper.findValidCode(phone, code, businessType.getCode());
        if (smsCodePO == null) {
            return false;
        }
        return userSmsCodeMapper.markUsed(smsCodePO.getId()) > 0;
    }
}
