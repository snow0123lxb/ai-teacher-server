package com.aiteacher.server.user.application.command;

import com.aiteacher.server.common.model.Grade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserProfileCommand {

    @NotBlank(message = "头像不能为空")
    private String avatar;

    @NotBlank(message = "昵称不能为空")
    private String nickname;

    @NotBlank(message = "用户ID不能为空")
    private String userId;

    @NotNull(message = "年级不能为空")
    private Grade grade;
}
