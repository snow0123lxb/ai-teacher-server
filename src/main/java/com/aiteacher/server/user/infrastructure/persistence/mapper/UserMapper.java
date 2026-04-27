package com.aiteacher.server.user.infrastructure.persistence.mapper;

import com.aiteacher.server.user.infrastructure.persistence.po.UserPO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {

    @Select("select id, phone, user_id, nickname, avatar, grade, created_at, updated_at from ai_user where phone = #{phone} limit 1")
    UserPO findByPhone(String phone);

    @Select("select id, phone, user_id, nickname, avatar, grade, created_at, updated_at from ai_user where user_id = #{userId} limit 1")
    UserPO findByUserId(String userId);

    @Select("select id, phone, user_id, nickname, avatar, grade, created_at, updated_at from ai_user where id = #{id} limit 1")
    UserPO findById(Long id);

    @Insert("""
            insert into ai_user(phone, user_id, nickname, avatar, grade, created_at, updated_at)
            values(#{phone}, #{userId}, #{nickname}, #{avatar}, #{grade}, now(), now())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserPO userPO);

    @Update("""
            update ai_user
            set user_id = #{userId},
                nickname = #{nickname},
                avatar = #{avatar},
                grade = #{grade},
                updated_at = now()
            where id = #{id}
            """)
    int update(UserPO userPO);
}
