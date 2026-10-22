package com.zwznkj.rcs.v3.sdk.spring;

import com.zwznkj.rcs.v3.sdk.AgvClient;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;

/**
 * agv.api.enabled=true 时注册 REST 接口。
 */
@Configuration(proxyBeanMethods = false)
@AutoConfigureAfter(AgvAutoConfiguration.class)
@ConditionalOnClass({RestController.class, AgvClient.class})
@ConditionalOnBean(AgvClient.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "agv.api", name = "enabled", havingValue = "true")
public class AgvWebAutoConfiguration {

    @Bean
    public AgvSdkController agvSdkController(AgvClient agvClient) {
        return new AgvSdkController(agvClient);
    }
}
