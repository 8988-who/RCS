package com.zwznkj.rcs.v4.sdk.spring;

import com.zwznkj.rcs.v4.sdk.RcsClient;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;

/**
 * rcs.api.enabled=true 时注册 REST 接口。
 */
@Configuration(proxyBeanMethods = false)
@AutoConfigureAfter(RcsAutoConfiguration.class)
@ConditionalOnClass({RestController.class, RcsClient.class})
@ConditionalOnBean(RcsClient.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "rcs.api", name = "enabled", havingValue = "true")
public class RcsWebAutoConfiguration {

    @Bean
    public RcsSdkController rcsSdkController(RcsClient rcsClient) {
        return new RcsSdkController(rcsClient);
    }
}
