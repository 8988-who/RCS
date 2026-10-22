package com.zwznkj.rcs.v3.sdk;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 基于 JDK HttpClient 的 JSON POST 传输层。
 */
final class HttpTransport {

    private static final String CONTENT_TYPE = "Content-Type";
    private static final String JSON_CONTENT_TYPE = "application/json;charset=UTF-8";

    private final AgvClientConfig config;
    private final HttpClient httpClient;

    HttpTransport(AgvClientConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(config.getConnectTimeout())
                .build();
    }

    String post(String methodName, Map<String, Object> params) {
        URI uri = URI.create(config.getBaseUrl() + "/" + methodName);
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                .timeout(config.getRequestTimeout())
                .POST(HttpRequest.BodyPublishers.ofString(Json.toJson(params), StandardCharsets.UTF_8));

        boolean contentTypeConfigured = false;
        for (Map.Entry<String, String> header : config.getHeaders().entrySet()) {
            builder.header(header.getKey(), header.getValue());
            if (CONTENT_TYPE.equalsIgnoreCase(header.getKey())) {
                contentTypeConfigured = true;
            }
        }
        if (!contentTypeConfigured) {
            builder.header(CONTENT_TYPE, JSON_CONTENT_TYPE);
        }

        try {
            HttpResponse<String> response = httpClient.send(
                    builder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 400) {
                throw new AgvException("AGV 接口[" + methodName + "]返回 HTTP " + response.statusCode()
                        + "，响应：" + response.body());
            }
            return response.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AgvException("调用 AGV 接口[" + methodName + "]被中断", e);
        } catch (IOException e) {
            throw new AgvException("调用 AGV 接口[" + methodName + "]失败", e);
        }
    }
}
