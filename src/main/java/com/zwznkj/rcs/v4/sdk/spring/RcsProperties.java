package com.zwznkj.rcs.v4.sdk.spring;

import com.zwznkj.rcs.v4.sdk.RcsClientConfig;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * application.yml 中以 rcs 开头的配置。
 */
@ConfigurationProperties(prefix = "rcs")
public class RcsProperties {

    /**
     * RCS 服务地址，例如 http://127.0.0.1:8080
     */
    private String baseUrl;

    /**
     * 协议版本，对应请求头 X-lr-version，默认 4.3
     */
    private String version = "4.3";

    private Duration connectTimeout = Duration.ofSeconds(5);

    private Duration requestTimeout = Duration.ofSeconds(30);

    private Map<String, String> headers = new LinkedHashMap<>();

    private Api api = new Api();

    public RcsClientConfig toClientConfig() {
        return RcsClientConfig.builder()
                .baseUrl(baseUrl)
                .version(version)
                .connectTimeout(connectTimeout)
                .requestTimeout(requestTimeout)
                .headers(headers)
                .build();
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Duration getRequestTimeout() {
        return requestTimeout;
    }

    public void setRequestTimeout(Duration requestTimeout) {
        this.requestTimeout = requestTimeout;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public Api getApi() {
        return api;
    }

    public void setApi(Api api) {
        this.api = api;
    }

    public static class Api {

        /**
         * 是否开启 jar 自带的 REST 接口
         */
        private boolean enabled = false;

        /**
         * REST 接口路径前缀
         */
        private String basePath = "/api/v1/agv";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getBasePath() {
            return basePath;
        }

        public void setBasePath(String basePath) {
            this.basePath = basePath;
        }
    }
}
