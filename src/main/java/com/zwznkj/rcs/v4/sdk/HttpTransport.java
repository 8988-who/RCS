package com.zwznkj.rcs.v4.sdk;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 基于 JDK 的 JSON POST 传输层，按 RCS v4 协议附带 X-lr-* 请求头。
 */
final class HttpTransport {

    private static final System.Logger LOG = System.getLogger(HttpTransport.class.getName());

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
        if (config.isInsecureSkipVerify()) {
            LOG.log(System.Logger.Level.WARNING,
                    "RCS SDK 已开启 insecure-skip-verify，将跳过证书和主机名校验，仅限测试环境使用");
        }
    }

    String post(String path, Map<String, Object> params) {
        String normalizedPath = path.startsWith("/") ? path.substring(1) : path;
        URI uri = URI.create(config.getBaseUrl() + "/" + normalizedPath);
        String body = Json.toJson(params);
        Map<String, String> headers = buildHeaders();
        if (config.isInsecureSkipVerify()) {
            return postInsecure(path, uri, body, headers);
        }
        return postSecure(path, uri, body, headers);
    }

    private String postSecure(String path, URI uri, String body, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                .timeout(config.getRequestTimeout())
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
        headers.forEach(builder::header);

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

    /**
     * 跳过证书与主机名校验的请求实现。
     * java.net.http.HttpClient 会强制开启主机名校验，因此这里使用 HttpsURLConnection。
     */
    private String postInsecure(String path, URI uri, String body, Map<String, String> headers) {
        HttpsURLConnection connection = null;
        try {
            connection = (HttpsURLConnection) uri.toURL().openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout((int) config.getConnectTimeout().toMillis());
            connection.setReadTimeout((int) config.getRequestTimeout().toMillis());
            connection.setDoOutput(true);
            connection.setHostnameVerifier((hostname, session) -> true);
            connection.setSSLSocketFactory(trustAllSslContext().getSocketFactory());
            for (Map.Entry<String, String> header : headers.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }

            try (OutputStream output = connection.getOutputStream()) {
                output.write(body.getBytes(StandardCharsets.UTF_8));
            }

            int status = connection.getResponseCode();
            InputStream input = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            String responseBody = readAll(input);
            if (status >= 400) {
                throw new RcsException("RCS接口[" + path + "]返回 HTTP " + status
                        + "，响应：" + responseBody);
            }
            return responseBody;
        } catch (IOException e) {
            throw new RcsException("调用RCS接口[" + path + "]失败", e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private Map<String, String> buildHeaders() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put(HEADER_REQUEST_ID, uuid32());
        headers.put(HEADER_TRACE_ID, uuid32());
        if (config.getVersion() != null && !config.getVersion().trim().isEmpty()) {
            headers.put(HEADER_VERSION, config.getVersion());
        }

        boolean contentTypeConfigured = false;
        for (Map.Entry<String, String> header : config.getHeaders().entrySet()) {
            headers.put(header.getKey(), header.getValue());
            if (CONTENT_TYPE.equalsIgnoreCase(header.getKey())) {
                contentTypeConfigured = true;
            }
        }
        if (!contentTypeConfigured) {
            headers.put(CONTENT_TYPE, JSON_CONTENT_TYPE);
        }
        return headers;
    }

    private static String readAll(InputStream input) throws IOException {
        if (input == null) {
            return "";
        }
        try (InputStream stream = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int length;
            while ((length = stream.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static String uuid32() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static SSLContext trustAllSslContext() {
        try {
            TrustManager[] trustAll = new TrustManager[]{new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            }};
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustAll, new SecureRandom());
            return sslContext;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("初始化跳过SSL校验失败", e);
        }
    }
}
