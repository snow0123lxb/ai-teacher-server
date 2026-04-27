package com.aiteacher.server.user.infrastructure.sms;

import com.aiteacher.server.common.exception.BusinessException;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import org.springframework.stereotype.Component;

@Component
public class AliyunSmsCodeSender implements SmsCodeSender {

    private final SmsProperties smsProperties;

    public AliyunSmsCodeSender(SmsProperties smsProperties) {
        this.smsProperties = smsProperties;
    }

    @Override
    public SmsProvider provider() {
        return SmsProvider.ALIYUN;
    }

    @Override
    public SmsSendResult send(SmsSendRequest request) {
        SmsProperties.Aliyun config = smsProperties.getAliyun();
        validateConfig(config, request);
        try {
            Config clientConfig = new Config()
                    .setAccessKeyId(config.getAccessKeyId())
                    .setAccessKeySecret(config.getAccessKeySecret());
            clientConfig.setEndpoint(config.getEndpoint());
            Client client = new Client(clientConfig);

            String templateCode = config.getTemplateCode().get(request.getBusinessType().getCode());
            String templateParam = buildTemplateParam(config.getTemplateParamName(), request.getCode());
            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(request.getPhone())
                    .setSignName(config.getSignName())
                    .setTemplateCode(templateCode)
                    .setTemplateParam(templateParam);

            SendSmsResponse response = client.sendSms(sendSmsRequest);
            String responseCode = response.getBody() == null ? null : response.getBody().getCode();
            if (!"OK".equals(responseCode)) {
                String message = response.getBody() == null ? "阿里云短信发送失败" : response.getBody().getMessage();
                throw new BusinessException("SMS_SEND_FAILED", message);
            }
            return SmsSendResult.builder()
                    .provider(SmsProvider.ALIYUN)
                    .providerRequestId(response.getBody().getRequestId())
                    .providerBizId(response.getBody().getBizId())
                    .build();
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("SMS_SEND_FAILED", "阿里云短信发送异常: " + ex.getMessage());
        }
    }

    private void validateConfig(SmsProperties.Aliyun config, SmsSendRequest request) {
        if (isBlank(config.getAccessKeyId()) || isBlank(config.getAccessKeySecret())
                || isBlank(config.getSignName())
                || isBlank(config.getTemplateCode().get(request.getBusinessType().getCode()))) {
            throw new BusinessException("SMS_CONFIG_MISSING", "阿里云短信配置不完整");
        }
    }

    private String buildTemplateParam(String paramName, String code) {
        return "{\"" + paramName + "\":\"" + code + "\"}";
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
