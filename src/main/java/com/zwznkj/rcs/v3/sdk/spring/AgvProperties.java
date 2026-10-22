package com.zwznkj.rcs.v3.sdk.spring;

import com.zwznkj.rcs.v3.sdk.AgvClientConfig;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * application.yml 中以 agv 开头的配置。
 */
@ConfigurationProperties(prefix = "agv")
public class AgvProperties {

    /**
     * AGV 调度系统地址，例如 http://127.0.0.1:8181/rcs
     */
    private String baseUrl;

    /**
     * 地图简称，对应原系统参数 wms.agv.mapCode
     */
    private String mapCode;

    private Duration connectTimeout = Duration.ofSeconds(5);

    private Duration requestTimeout = Duration.ofSeconds(30);

    private Map<String, String> headers = new LinkedHashMap<>();

    private Api api = new Api();

    public AgvClientConfig toClientConfig() {
        return AgvClientConfig.builder()
                .baseUrl(baseUrl)
                .mapCode(mapCode)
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

    public String getMapCode() {
        return mapCode;
    }

    public void setMapCode(String mapCode) {
        this.mapCode = mapCode;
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
        private String basePath = "/business/agv";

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
