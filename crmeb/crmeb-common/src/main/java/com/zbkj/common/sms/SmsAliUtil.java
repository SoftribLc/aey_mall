package com.zbkj.common.sms;

import com.aliyun.auth.credentials.Credential;
import com.aliyun.auth.credentials.provider.StaticCredentialProvider;
import com.aliyun.sdk.service.dysmsapi20170525.AsyncClient;
import com.aliyun.sdk.service.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.sdk.service.dysmsapi20170525.models.SendSmsResponse;
import com.zbkj.common.exception.CrmebException;
import darabonba.core.client.ClientOverrideConfiguration;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * 阿里云短信工具类
 */
@Slf4j
public class SmsAliUtil {

    // 阿里云短信配置
    private static final String ACCESS_KEY_ID = "LTAI5tRnyym4uN7gco3UN9WR";
    private static final String ACCESS_KEY_SECRET = "WooaDtpRvGpEEK5bh76qQmydB2E7ss";
    private static final String SIGN_NAME = "安易云";
    private static final String TEMPLATE_CODE = "SMS_499260167";
    private static final String ENDPOINT = "dysmsapi.aliyuncs.com";
    private static final String REGION = "cn-chengdu";

    private static final class AsyncClientHolder {
        static final AsyncClient asyncClient = createAsyncClient();
    }

    /**
     * 获取单例 AsyncClient
     *
     * @return AsyncClient
     */
    private static AsyncClient getAsyncClient() {
        return AsyncClientHolder.asyncClient;
    }

    /**
     * 创建 AsyncClient
     *
     * @return AsyncClient
     */
    private static AsyncClient createAsyncClient() {
        try {
            StaticCredentialProvider provider = StaticCredentialProvider.create(Credential.builder()
                    .accessKeyId(ACCESS_KEY_ID)
                    .accessKeySecret(ACCESS_KEY_SECRET)
                    .build());

            AsyncClient client = AsyncClient.builder()
                    .region(REGION)
                    .credentialsProvider(provider)
                    .overrideConfiguration(
                            ClientOverrideConfiguration.create().setEndpointOverride(ENDPOINT)
                                    .setConnectTimeout(Duration.ofSeconds(300))
                    ).build();

            log.info("阿里云短信 AsyncClient 初始化成功");
            return client;
        } catch (Exception e) {
            log.error("阿里云短信 AsyncClient 初始化失败", e);
            throw new CrmebException("阿里云短信客户端初始化失败");
        }
    }

    /**
     * 发送短信验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 是否发送成功
     */
    public static Boolean sendCode(String phone, String code) {
        try {
            AsyncClient client = getAsyncClient();

            // 构建模板参数
            String templateParam = String.format("{\"code\":\"%s\"}", code);

            // 构建发送请求
            SendSmsRequest sendSmsRequest = SendSmsRequest.builder()
                    .phoneNumbers(phone)
                    .signName(SIGN_NAME)
                    .templateCode(TEMPLATE_CODE)
                    .templateParam(templateParam)
                    .build();

            // 异步发送短信
            CompletableFuture<SendSmsResponse> response = client.sendSms(sendSmsRequest);
            SendSmsResponse resp = response.get();

            // 检查发送结果
            if ("OK".equals(resp.getBody().getCode())) {
                log.info("阿里云短信发送成功，手机号：{}，验证码：{}", phone, code);
                return true;
            } else {
                log.error("阿里云短信发送失败，手机号：{}，错误码：{}，错误信息：{}",
                        phone, resp.getBody().getCode(), resp.getBody().getMessage());
                return false;
            }
        } catch (Exception e) {
            log.error("阿里云短信发送异常，手机号：{}", phone, e);
            return false;
        }
    }
}
