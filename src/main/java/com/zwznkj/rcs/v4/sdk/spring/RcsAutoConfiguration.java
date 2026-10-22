package com.zwznkj.rcs.v4.sdk.spring;

import com.zwznkj.rcs.v4.sdk.DefaultRcsClient;
import com.zwznkj.rcs.v4.sdk.RcsClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 自动注册 RcsClient，使用方只需在 application.yml 配置 rcs.base-url。
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(RcsClient.class)
@EnableConfigurationProperties(RcsProperties.class)
public class RcsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RcsClient rcsClient(RcsProperties properties) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().trim().isEmpty()) {
            throw new IllegalStateException(
                    "未配置 rcs.base-url，请在 application.yml 中配置 RCS 地址，例如："
                            + "rcs.base-url: http://127.0.0.1:8080");
        }
        return new DefaultRcsClient(properties.toClientConfig());
    }
}
