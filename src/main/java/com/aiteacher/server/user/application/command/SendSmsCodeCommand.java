package com.aiteacher.server.user.application.command;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendSmsCodeCommand {

    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "业务类型不能为空")
    private String businessType;
}
