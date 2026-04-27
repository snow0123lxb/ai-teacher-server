package com.aiteacher.server.user.infrastructure.persistence.mapper;

import com.aiteacher.server.user.infrastructure.persistence.po.UserLoginTokenPO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserLoginTokenMapper {

    @Insert("""
            insert into user_login_token(user_id, token, expired_at, created_at)
            values(#{userId}, #{token}, #{expiredAt}, now())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserLoginTokenPO tokenPO);

    @Select("""
            select id, user_id, token, expired_at, created_at
            from user_login_token
            where token = #{token}
              and expired_at > now()
            order by id desc
            limit 1
            """)
    UserLoginTokenPO findValidToken(String token);
}
