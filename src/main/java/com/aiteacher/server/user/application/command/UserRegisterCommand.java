package com.aiteacher.server.user.application.command;

import com.aiteacher.server.common.model.Grade;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegisterCommand {

    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "短信验证码不能为空")
    private String smsCode;

    private String nickname;

    private String avatar;

    private String userId;

    private Grade grade;
}
