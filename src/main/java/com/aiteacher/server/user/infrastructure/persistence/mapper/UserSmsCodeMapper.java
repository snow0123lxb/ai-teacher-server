package com.aiteacher.server.user.infrastructure.persistence.mapper;

import com.aiteacher.server.user.infrastructure.persistence.po.UserSmsCodePO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserSmsCodeMapper {

    @Insert("""
            insert into user_sms_code(phone, code, business_type, used, expired_at, created_at)
            values(#{phone}, #{code}, #{businessType}, #{used}, #{expiredAt}, now())
            """)
    int insert(UserSmsCodePO userSmsCodePO);

    @Select("""
            select id, phone, code, business_type, used, expired_at, created_at
            from user_sms_code
            where phone = #{phone}
              and code = #{code}
              and business_type = #{businessType}
              and used = 0
              and expired_at > now()
            order by id desc
            limit 1
            """)
    UserSmsCodePO findValidCode(@Param("phone") String phone,
                                @Param("code") String code,
                                @Param("businessType") String businessType);

    @Update("update user_sms_code set used = 1 where id = #{id} and used = 0")
    int markUsed(Long id);
}
