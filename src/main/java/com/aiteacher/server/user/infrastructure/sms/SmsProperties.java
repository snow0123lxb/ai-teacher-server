package com.aiteacher.server.user.infrastructure.sms;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "sms")
public class SmsProperties {

    private String provider = "mock";
    private int codeExpireSeconds = 300;
    private Mock mock = new Mock();
    private Aliyun aliyun = new Aliyun();
    private Tencent tencent = new Tencent();

    @Getter
    @Setter
    public static class Mock {
        private boolean returnDebugCode = true;
    }

    @Getter
    @Setter
    public static class Aliyun {
        private String accessKeyId;
        private String accessKeySecret;
        private String endpoint = "dysmsapi.aliyuncs.com";
        private String signName;
        private String templateParamName = "code";
        private Map<String, String> templateCode = new HashMap<>();
    }

    @Getter
    @Setter
    public static class Tencent {
        private String secretId;
        private String secretKey;
        private String endpoint = "sms.tencentcloudapi.com";
        private String sdkAppId;
        private String signName;
        private String region = "ap-guangzhou";
        private String senderId = "";
        private String extendCode = "";
        private Map<String, String> templateId = new HashMap<>();
    }
}
