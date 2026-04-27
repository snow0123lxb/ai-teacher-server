package com.aiteacher.server.user.infrastructure.sms;

import com.aiteacher.server.common.exception.BusinessException;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sms.v20190711.SmsClient;
import com.tencentcloudapi.sms.v20190711.models.SendSmsRequest;
import com.tencentcloudapi.sms.v20190711.models.SendSmsResponse;
import com.tencentcloudapi.sms.v20190711.models.SendStatus;
import org.springframework.stereotype.Component;

@Component
public class TencentSmsCodeSender implements SmsCodeSender {

    private final SmsProperties smsProperties;

    public TencentSmsCodeSender(SmsProperties smsProperties) {
        this.smsProperties = smsProperties;
    }

    @Override
    public SmsProvider provider() {
        return SmsProvider.TENCENT;
    }

    @Override
    public SmsSendResult send(SmsSendRequest request) {
        SmsProperties.Tencent config = smsProperties.getTencent();
        validateConfig(config, request);
        try {
            Credential credential = new Credential(config.getSecretId(), config.getSecretKey());
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint(config.getEndpoint());
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);

            SmsClient client = new SmsClient(credential, config.getRegion(), clientProfile);
            SendSmsRequest sendSmsRequest = new SendSmsRequest();
            sendSmsRequest.setSmsSdkAppid(config.getSdkAppId());
            sendSmsRequest.setSign(config.getSignName());
            sendSmsRequest.setTemplateID(config.getTemplateId().get(request.getBusinessType().getCode()));
            sendSmsRequest.setPhoneNumberSet(new String[]{"+86" + request.getPhone()});
            sendSmsRequest.setTemplateParamSet(new String[]{request.getCode()});
            sendSmsRequest.setSenderId(config.getSenderId());
            sendSmsRequest.setExtendCode(config.getExtendCode());

            SendSmsResponse response = client.SendSms(sendSmsRequest);
            SendStatus[] statusSet = response.getSendStatusSet();
            if (statusSet == null || statusSet.length == 0 || !"Ok".equalsIgnoreCase(statusSet[0].getCode())) {
                String message = (statusSet == null || statusSet.length == 0) ? "腾讯云短信发送失败" : statusSet[0].getMessage();
                throw new BusinessException("SMS_SEND_FAILED", message);
            }
            return SmsSendResult.builder()
                    .provider(SmsProvider.TENCENT)
                    .providerRequestId(response.getRequestId())
                    .providerBizId(statusSet[0].getSerialNo())
                    .build();
        } catch (BusinessException ex) {
            throw ex;
        } catch (TencentCloudSDKException ex) {
            throw new BusinessException("SMS_SEND_FAILED", "腾讯云短信发送异常: " + ex.getMessage());
        }
    }

    private void validateConfig(SmsProperties.Tencent config, SmsSendRequest request) {
        if (isBlank(config.getSecretId()) || isBlank(config.getSecretKey())
                || isBlank(config.getSdkAppId()) || isBlank(config.getSignName())
                || isBlank(config.getTemplateId().get(request.getBusinessType().getCode()))) {
            throw new BusinessException("SMS_CONFIG_MISSING", "腾讯云短信配置不完整");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
