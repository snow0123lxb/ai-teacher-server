package com.aiteacher.server.user.interfaces.rest;

import com.aiteacher.server.common.api.ApiResponse;
import com.aiteacher.server.user.application.command.SendSmsCodeCommand;
import com.aiteacher.server.user.application.command.UpdateUserProfileCommand;
import com.aiteacher.server.user.application.command.UserLoginCommand;
import com.aiteacher.server.user.application.command.UserRegisterCommand;
import com.aiteacher.server.user.application.dto.LoginResultDTO;
import com.aiteacher.server.user.application.dto.SendSmsCodeResultDTO;
import com.aiteacher.server.user.application.dto.UserProfileDTO;
import com.aiteacher.server.user.application.service.UserApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "用户模块接口")
public class UserController {

    private final UserApplicationService userApplicationService;

    @PostMapping("/sms-code/send")
    @Operation(summary = "发送短信验证码", description = "支持 REGISTER 和 LOGIN 两种业务类型；当前默认使用 mock 方式返回调试验证码。")
    public ApiResponse<SendSmsCodeResultDTO> sendSmsCode(@Valid @RequestBody SendSmsCodeCommand command) {
        return ApiResponse.success(userApplicationService.sendSmsCode(command));
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "使用手机号 + 短信验证码完成注册，注册成功后直接返回登录 token。")
    public ApiResponse<LoginResultDTO> register(@Valid @RequestBody UserRegisterCommand command) {
        return ApiResponse.success(userApplicationService.register(command));
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "使用手机号 + 短信验证码完成登录。")
    public ApiResponse<LoginResultDTO> login(@Valid @RequestBody UserLoginCommand command) {
        return ApiResponse.success(userApplicationService.login(command));
    }

    @GetMapping("/me")
    @Operation(summary = "查看当前用户基础信息")
    public ApiResponse<UserProfileDTO> getProfile(@RequestHeader("Authorization") String authorization) {
        Long userPk = userApplicationService.parseUserIdByToken(extractToken(authorization));
        return ApiResponse.success(userApplicationService.getProfile(userPk));
    }

    @PutMapping("/me")
    @Operation(summary = "编辑当前用户基础信息")
    public ApiResponse<UserProfileDTO> updateProfile(@RequestHeader("Authorization") String authorization,
                                                     @Valid @RequestBody UpdateUserProfileCommand command) {
        Long userPk = userApplicationService.parseUserIdByToken(extractToken(authorization));
        return ApiResponse.success(userApplicationService.updateProfile(userPk, command));
    }

    private String extractToken(String authorization) {
        if (authorization == null) {
            return null;
        }
        return authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;
    }
}
