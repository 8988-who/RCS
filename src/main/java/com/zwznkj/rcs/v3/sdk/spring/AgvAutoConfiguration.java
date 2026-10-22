package com.zwznkj.rcs.v3.sdk.spring;

import com.zwznkj.rcs.v3.sdk.AgvClient;
import com.zwznkj.rcs.v3.sdk.DefaultAgvClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 自动注册 AgvClient，使用方只需在 application.yml 配置 agv.base-url。
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(AgvClient.class)
@EnableConfigurationProperties(AgvProperties.class)
public class AgvAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AgvClient agvClient(AgvProperties properties) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().trim().isEmpty()) {
            throw new IllegalStateException(
                    "未配置 agv.base-url，请在 application.yml 中配置 AGV/RCS 地址，例如："
                            + "agv.base-url: http://127.0.0.1:8182/rcms/services/rest/hikRpcService");
        }
        return new DefaultAgvClient(properties.toClientConfig());
    }
}
