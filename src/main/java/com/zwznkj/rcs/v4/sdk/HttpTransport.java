package com.zwznkj.rcs.v4.sdk;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

/**
 * 基于 JDK HttpClient 的 JSON POST 传输层，按 RCS v4 协议附带 X-lr-* 请求头。
 */
final class HttpTransport {

    private static final String HEADER_REQUEST_ID = "X-lr-request-id";
    private static final String HEADER_VERSION = "X-lr-version";
    private static final String HEADER_TRACE_ID = "X-lr-trace-id";
    private static final String CONTENT_TYPE = "Content-Type";
    private static final String JSON_CONTENT_TYPE = "application/json;charset=UTF-8";

    private final RcsClientConfig config;
    private final HttpClient httpClient;

    HttpTransport(RcsClientConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(config.getConnectTimeout())
                .build();
    }

    String post(String path, Map<String, Object> params) {
        String normalizedPath = path.startsWith("/") ? path.substring(1) : path;
        URI uri = URI.create(config.getBaseUrl() + "/" + normalizedPath);

        HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                .timeout(config.getRequestTimeout())
                .header(HEADER_REQUEST_ID, uuid32())
                .header(HEADER_TRACE_ID, uuid32())
                .POST(HttpRequest.BodyPublishers.ofString(Json.toJson(params), StandardCharsets.UTF_8));

        if (config.getVersion() != null && !config.getVersion().trim().isEmpty()) {
            builder.header(HEADER_VERSION, config.getVersion());
        }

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
                throw new RcsException("RCS接口[" + path + "]返回 HTTP " + response.statusCode()
                        + "，响应：" + response.body());
            }
            return response.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RcsException("调用RCS接口[" + path + "]被中断", e);
        } catch (IOException e) {
            throw new RcsException("调用RCS接口[" + path + "]失败", e);
        }
    }

    private static String uuid32() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
