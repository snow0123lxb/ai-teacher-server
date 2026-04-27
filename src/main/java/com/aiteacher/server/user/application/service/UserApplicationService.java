package com.aiteacher.server.user.application.service;

import com.aiteacher.server.common.exception.BusinessException;
import com.aiteacher.server.common.util.PhoneUtil;
import com.aiteacher.server.user.application.command.UpdateUserProfileCommand;
import com.aiteacher.server.user.application.command.UserLoginCommand;
import com.aiteacher.server.user.application.command.UserRegisterCommand;
import com.aiteacher.server.user.application.command.SendSmsCodeCommand;
import com.aiteacher.server.user.application.dto.LoginResultDTO;
import com.aiteacher.server.user.application.dto.SendSmsCodeResultDTO;
import com.aiteacher.server.user.application.dto.UserProfileDTO;
import com.aiteacher.server.user.domain.model.SmsCodeBusinessType;
import com.aiteacher.server.user.domain.model.User;
import com.aiteacher.server.user.domain.model.UserLoginToken;
import com.aiteacher.server.user.domain.model.UserSmsCode;
import com.aiteacher.server.user.domain.repository.UserLoginTokenRepository;
import com.aiteacher.server.user.domain.repository.UserRepository;
import com.aiteacher.server.user.domain.repository.UserSmsCodeRepository;
import com.aiteacher.server.user.domain.service.UserDomainService;
import com.aiteacher.server.user.infrastructure.sms.SmsCodeSenderRouter;
import com.aiteacher.server.user.infrastructure.sms.SmsProperties;
import com.aiteacher.server.user.infrastructure.sms.SmsSendRequest;
import com.aiteacher.server.user.infrastructure.sms.SmsSendResult;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserApplicationService {

    private final UserRepository userRepository;
    private final UserSmsCodeRepository userSmsCodeRepository;
    private final UserLoginTokenRepository userLoginTokenRepository;
    private final UserDomainService userDomainService;
    private final SmsCodeSenderRouter smsCodeSenderRouter;
    private final SmsProperties smsProperties;
    private final AuthProperties authProperties;

    @Transactional
    public SendSmsCodeResultDTO sendSmsCode(SendSmsCodeCommand command) {
        PhoneUtil.validateMainlandPhone(command.getPhone());
        SmsCodeBusinessType businessType = SmsCodeBusinessType.of(command.getBusinessType());
        validateSmsBizPrecondition(command.getPhone(), businessType);

        String smsCode = generateSmsCode();
        SmsSendResult smsSendResult = smsCodeSenderRouter.send(SmsSendRequest.builder()
                .phone(command.getPhone())
                .code(smsCode)
                .businessType(businessType)
                .build());

        userSmsCodeRepository.save(UserSmsCode.builder()
                .phone(command.getPhone())
                .code(smsCode)
                .businessType(businessType)
                .used(0)
                .expiredAt(LocalDateTime.now().plusSeconds(smsProperties.getCodeExpireSeconds()))
                .build());

        return SendSmsCodeResultDTO.builder()
                .provider(smsCodeSenderRouter.currentProvider().getCode())
                .businessType(businessType.getCode())
                .expireSeconds(smsProperties.getCodeExpireSeconds())
                .debugCode(smsSendResult.getDebugCode())
                .build();
    }

    @Transactional
    public LoginResultDTO register(UserRegisterCommand command) {
        PhoneUtil.validateMainlandPhone(command.getPhone());
        verifySmsCode(command.getPhone(), command.getSmsCode(), SmsCodeBusinessType.REGISTER);
        userDomainService.ensurePhoneNotRegistered(command.getPhone());
        userDomainService.ensureUserIdAvailable(command.getUserId(), null);

        User user = User.builder()
                .phone(command.getPhone())
                .avatar(command.getAvatar())
                .nickname(command.getNickname())
                .userId(command.getUserId())
                .grade(command.getGrade())
                .build();
        user.initProfileIfNecessary();
        userDomainService.ensureUserIdAvailable(user.getUserId(), null);

        Long userPk = userRepository.save(user);
        User savedUser = userRepository.findById(userPk)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        return buildLoginResult(savedUser);
    }

    @Transactional
    public LoginResultDTO login(UserLoginCommand command) {
        PhoneUtil.validateMainlandPhone(command.getPhone());
        verifySmsCode(command.getPhone(), command.getSmsCode(), SmsCodeBusinessType.LOGIN);

        User user = userRepository.findByPhone(command.getPhone())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户未注册"));
        return buildLoginResult(user);
    }

    public UserProfileDTO getProfile(Long userPk) {
        User user = userRepository.findById(userPk)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        return toProfileDTO(user);
    }

    @Transactional
    public UserProfileDTO updateProfile(Long userPk, UpdateUserProfileCommand command) {
        User user = userRepository.findById(userPk)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        userDomainService.ensureUserIdAvailable(command.getUserId(), userPk);
        user.updateProfile(command.getAvatar(), command.getNickname(), command.getUserId(), command.getGrade());
        userRepository.update(user);
        return toProfileDTO(userRepository.findById(userPk)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在")));
    }

    public Long parseUserIdByToken(String token) {
        if (token == null || token.isBlank()) {
            throw new BusinessException("UNAUTHORIZED", "登录态无效");
        }
        return userLoginTokenRepository.findValidToken(token)
                .map(UserLoginToken::getUserId)
                .orElseThrow(() -> new BusinessException("UNAUTHORIZED", "登录态无效或已过期"));
    }

    private void verifySmsCode(String phone, String smsCode, SmsCodeBusinessType businessType) {
        boolean success = userSmsCodeRepository.verifyAndConsume(phone, smsCode, businessType);
        if (!success) {
            throw new BusinessException("SMS_CODE_INVALID", "短信验证码错误或已失效");
        }
    }

    private void validateSmsBizPrecondition(String phone, SmsCodeBusinessType businessType) {
        boolean registered = userRepository.findByPhone(phone).isPresent();
        if (businessType == SmsCodeBusinessType.REGISTER && registered) {
            throw new BusinessException("USER_EXISTS", "该手机号已注册，请直接登录");
        }
        if (businessType == SmsCodeBusinessType.LOGIN && !registered) {
            throw new BusinessException("USER_NOT_FOUND", "该手机号未注册，请先注册");
        }
    }

    private String generateSmsCode() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
    }

    private LoginResultDTO buildLoginResult(User user) {
        UserLoginToken token = UserLoginToken.builder()
                .userId(user.getId())
                .token(UUID.randomUUID().toString().replace("-", ""))
                .expiredAt(LocalDateTime.now().plusHours(authProperties.getTokenExpireHours()))
                .build();
        userLoginTokenRepository.save(token);
        return LoginResultDTO.builder()
                .token(token.getToken())
                .userInfo(toProfileDTO(user))
                .build();
    }

    private UserProfileDTO toProfileDTO(User user) {
        return UserProfileDTO.builder()
                .avatar(user.getAvatar())
                .nickname(user.getNickname())
                .userId(user.getUserId())
                .gradeCode(user.getGrade().getCode())
                .gradeName(user.getGrade().getDesc())
                .phone(user.getPhone())
                .build();
    }
}
