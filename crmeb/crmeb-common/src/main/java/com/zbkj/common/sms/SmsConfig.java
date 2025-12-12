package com.zbkj.common.sms;

import org.dromara.sms4j.aliyun.config.AlibabaConfig;
import org.dromara.sms4j.core.datainterface.SmsReadConfig;
import org.dromara.sms4j.core.factory.SmsFactory;
import org.dromara.sms4j.provider.config.BaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * SMS4J 短信配置
 */
@Component
public class SmsConfig implements SmsReadConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(SmsConfig.class);

    public static final String Ali_Config_Id = "alibaba";
    
    // ==================== 阿里云短信配置 ====================
    private static final String ALI_ACCESS_KEY_ID = "LTAI5tRnyym4uN7gco3UN9WR";
    private static final String ALI_ACCESS_KEY_SECRET = "WooaDtpRvGpEEK5bh76qQmydB2E7ss";
    private static final String ALI_SIGN_NAME = "安易云";
    private static final String ALI_TEMPLATE_CODE = "SMS_499260167";
    private static final String ALI_REQUEST_URL = "dysmsapi.aliyuncs.com";
    // ==================================================
    
    /**
     * 获取指定配置ID的短信配置
     * 
     * @param configId 配置ID
     * @return BaseConfig
     */
    @Override
    public BaseConfig getSupplierConfig(String configId) {
        if (Ali_Config_Id.equals(configId)) {
            return getAlibabaConfig();
        }
        logger.warn("不支持的短信配置ID：{}", configId);
        return null;
    }
    
    /**
     * 获取所有短信配置列表
     * 
     * @return List<BaseConfig>
     */
    @Override
    public List<BaseConfig> getSupplierConfigList() {
        List<BaseConfig> configList = new ArrayList<>();
        
        // 添加阿里云配置
        AlibabaConfig alibabaConfig = getAlibabaConfig();
        if (alibabaConfig != null) {
            configList.add(alibabaConfig);
        }
        
        return configList;
    }
    
    /**
     * 获取阿里云短信配置（硬编码）
     * 
     * @return AlibabaConfig
     */
    private AlibabaConfig getAlibabaConfig() {
        try {
            // 创建阿里云配置
            AlibabaConfig config = new AlibabaConfig();
            config.setConfigId(Ali_Config_Id); // 配置ID
            config.setAccessKeyId(ALI_ACCESS_KEY_ID);
            config.setAccessKeySecret(ALI_ACCESS_KEY_SECRET);
            config.setSignature(ALI_SIGN_NAME);
            config.setRequestUrl(ALI_REQUEST_URL);
            
            logger.info("阿里云短信配置加载成功，签名：{}", ALI_SIGN_NAME);
            return config;
            
        } catch (Exception e) {
            logger.error("加载阿里云短信配置失败", e);
            return null;
        }
    }
    
    /**
     * 在Spring容器刷新完成后初始化SMS4J
     * 
     * @param event 上下文刷新事件
     */
    @EventListener
    public void init(ContextRefreshedEvent event) {
        try {
            // 创建SmsBlend 短信实例（使用阿里云）
            SmsFactory.createSmsBlend(this, Ali_Config_Id);
            logger.info("SMS4J 阿里云短信服务初始化成功");
        } catch (Exception e) {
            logger.error("SMS4J 阿里云短信服务初始化失败", e);
        }
    }
    
    /**
     * 获取硬编码的模板CODE
     * 
     * @return 模板CODE
     */
    public static String getTemplateCode() {
        return ALI_TEMPLATE_CODE;
    }
}
