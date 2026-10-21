package com.wms.agv.sdk.spring;

import com.wms.agv.sdk.AgvClient;
import com.wms.agv.sdk.DefaultAgvClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 配置 agv.base-url 后自动注册 AgvClient。
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(AgvClient.class)
@ConditionalOnProperty(prefix = "agv", name = "base-url")
@EnableConfigurationProperties(AgvProperties.class)
public class AgvAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AgvClient agvClient(AgvProperties properties) {
        return new DefaultAgvClient(properties.toClientConfig());
    }
}
