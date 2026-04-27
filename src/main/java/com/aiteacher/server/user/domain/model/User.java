package com.aiteacher.server.user.domain.model;

import com.aiteacher.server.common.exception.BusinessException;
import com.aiteacher.server.common.model.Grade;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class User {

    private Long id;
    private String phone;
    private String userId;
    private String nickname;
    private String avatar;
    private Grade grade;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void initProfileIfNecessary() {
        if (nickname == null || nickname.isBlank()) {
            nickname = "用户" + phone.substring(phone.length() - 4);
        }
        if (userId == null || userId.isBlank()) {
            userId = "u" + phone.substring(phone.length() - 4)
                    + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        }
        if (grade == null) {
            grade = Grade.PRIMARY_1;
        }
        if (avatar == null || avatar.isBlank()) {
            avatar = "";
        }
    }

    public void updateProfile(String avatar, String nickname, String userId, Grade grade) {
        if (nickname == null || nickname.isBlank()) {
            throw new BusinessException("NICKNAME_EMPTY", "昵称不能为空");
        }
        if (userId == null || userId.isBlank()) {
            throw new BusinessException("USER_ID_EMPTY", "用户ID不能为空");
        }
        if (grade == null) {
            throw new BusinessException("GRADE_EMPTY", "年级不能为空");
        }
        this.avatar = avatar == null ? "" : avatar;
        this.nickname = nickname;
        this.userId = userId;
        this.grade = grade;
        this.updatedAt = LocalDateTime.now();
    }
}
