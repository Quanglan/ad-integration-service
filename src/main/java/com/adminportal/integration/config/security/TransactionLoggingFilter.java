package com.adminportal.integration.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@Order(-2) // Chạy trước AuthenticationFilter để ghi lại log ngay cả khi bị chặn xác thực
@Slf4j
public class TransactionLoggingFilter implements WebFilter {

    // Khai báo ObjectMapper để chuyển đổi Map sang JSON String
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        long startTime = System.currentTimeMillis();
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 1. Log thông tin Header và Path cơ bản
        log.info(">>> [TRANSACTION BEGIN] Method: {} | Path: {}", request.getMethod(), path);
        // Tạo Map để chứa các Header cần log
        Map<String, String> headersMap = new LinkedHashMap<>();
        headersMap.put("clientMessageId", request.getHeaders().getFirst("clientMessageId"));
        headersMap.put("clientTime", request.getHeaders().getFirst("clientTime"));
        headersMap.put("clientLocale", request.getHeaders().getFirst("clientLocale"));
        headersMap.put("Authorization", request.getHeaders().getFirst("Authorization"));

        try {
            // 2. Chuyển Map thành chuỗi JSON đẹp mắt
            String jsonHeaders = objectMapper.writeValueAsString(headersMap);
            log.info(">>> REQUEST_HEADERS: {}", jsonHeaders);
        } catch (Exception e) {
            log.error("Lỗi format JSON Header", e);
        }

        // 2. Xử lý Log Body cho các request POST/PUT/PATCH (Dùng Decorator để tránh mất Stream)
        if (isWriteMethod(request) && path.startsWith("/api")) {
            ServerHttpRequestDecorator requestDecorator = new ServerHttpRequestDecorator(request) {
                @Override
                public Flux<DataBuffer> getBody() {
                    return super.getBody().map(dataBuffer -> {
                        // 1. Giữ lại buffer để không làm mất dữ liệu của Controller
                        DataBuffer retainedBuffer = DataBufferUtils.retain(dataBuffer);

                        try {
                            // 2. Đọc dữ liệu từ buffer
                            byte[] bytes = new byte[retainedBuffer.readableByteCount()];
                            retainedBuffer.asByteBuffer().get(bytes);

                            // 3. Kỹ thuật "Docker thích": Parse sang JsonNode rồi write lại thành String
                            // Việc này tự động loại bỏ mọi dấu xuống dòng (\n) và khoảng trắng thừa
                            Object json = objectMapper.readValue(bytes, Object.class);
                            String flatBody = objectMapper.writeValueAsString(json);

                            log.info(">>> REQUEST_BODY: {}", flatBody);
                        } catch (Exception e) {
                            // Nếu không phải JSON (ví dụ text/plain), log bình thường nhưng xóa xuống dòng
                            byte[] bytes = new byte[retainedBuffer.readableByteCount()];
                            retainedBuffer.asByteBuffer().get(bytes);
                            String plainBody = new String(bytes, StandardCharsets.UTF_8)
                                    .replace("\n", "").replace("\r", "");
                            log.warn(">>> REQUEST_BODY (Plain): {}", plainBody);
                        }

                        return retainedBuffer;
                    });
                }
            };

            return chain.filter(exchange.mutate().request(requestDecorator).build())
                    .doFinally(signalType -> logEndTransaction(path, exchange, startTime));
        }

        // 3. Đối với các request GET hoặc không có Body
        return chain.filter(exchange)
                .doFinally(signalType -> logEndTransaction(path, exchange, startTime));
    }

    private boolean isWriteMethod(ServerHttpRequest request) {
        String method = request.getMethod().name();
        return "POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method);
    }

    private void logEndTransaction(String path, ServerWebExchange exchange, long startTime) {
        long duration = System.currentTimeMillis() - startTime;
        var response = exchange.getResponse();
        log.info("<<< [TRANSACTION END] Path: {} | Status: {} | Time: {}ms",
                path, response.getStatusCode(), duration);
    }
}