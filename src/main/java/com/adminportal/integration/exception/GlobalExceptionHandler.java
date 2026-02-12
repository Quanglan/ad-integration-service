package com.adminportal.integration.exception;

import com.adminportal.integration.util.Translator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Helper để xây dựng response đồng nhất
    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, ServerWebExchange exchange, String message, String error) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("message", message);
        response.put("error", error);
        response.put("status", status.value());
        response.put("path", exchange.getRequest().getPath().value());
        return new ResponseEntity<>(response, status);
    }

    private Locale getLocale(ServerWebExchange exchange){
        // 1. Lấy trực tiếp giá trị clientLocale từ Header của Request
        String clientLocale = exchange.getRequest().getHeaders().getFirst("clientLocale");

        // 2. Chuyển thành đối tượng Locale (Mặc định vi_VN nếu null/trống)
        Locale locale = (clientLocale != null && !clientLocale.isEmpty())
                ? org.springframework.util.StringUtils.parseLocaleString(clientLocale)
                : new Locale("vi", "VN");
        return locale;
    }
    // --- 1. VALIDATION: Lỗi Body JSON (Ví dụ: sai cú pháp JSON hoặc thiếu trường) ---
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<Map<String, Object>> handleBodyValid(WebExchangeBindException ex, ServerWebExchange exchange) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + Translator.toLocale(e.getDefaultMessage(), exchange))
                .collect(Collectors.joining(", "));

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                exchange,
                details,
                Translator.toLocale("error.bad_body_request", exchange)
        );
    }

    // --- 2. MEDIA TYPE: Lỗi gửi form-data thay vì JSON ---
    @ExceptionHandler(UnsupportedMediaTypeStatusException.class)
    public ResponseEntity<Map<String, Object>> handle415(UnsupportedMediaTypeStatusException ex, ServerWebExchange exchange) {
        Locale locale = getLocale(exchange);
        return buildResponse(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                exchange,
                Translator.getMessage("error.contenttype.format", locale),
                Translator.getMessage("error.bad_body_request", locale)
        );
    }

    // --- 3. CATCH-ALL: Lỗi hệ thống khác ---
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleAll(Exception ex, ServerWebExchange exchange) {
        Locale locale = getLocale(exchange);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                exchange,
                ex.getMessage(),
                Translator.getMessage("error.internal_server_error", locale)
        );
    }

    // --- 4. HEADER: Bắt lỗi thiếu các Required Header (clientTime, clientMessageId...) Body sai datatype---
    @ExceptionHandler(org.springframework.web.server.ServerWebInputException.class)
    public ResponseEntity<Map<String, Object>> handleWebInputException(
            org.springframework.web.server.ServerWebInputException ex,
            ServerWebExchange exchange) {

        Locale locale = getLocale(exchange);

        String message = ex.getReason();
        String errorTitleKey = "error.bad_header_request"; // Mặc định là lỗi Header

        // 3. KIỂM TRA LỖI SAI KIỂU DỮ LIỆU Ở BODY (ví dụ: idMatrix truyền x11111)
        Throwable cause = ex.getRootCause();
        if (cause instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException ife) {
            // Trích xuất tên trường bị lỗi trong Body
            String fieldName = ife.getPath().stream()
                    .map(com.fasterxml.jackson.databind.JsonMappingException.Reference::getFieldName)
                    .collect(java.util.stream.Collectors.joining("."));

            // Lấy kiểu dữ liệu mong muốn (ví dụ: Long)
            String targetType = ife.getTargetType().getSimpleName();

            // Cấu trúc message: "idMatrix: sai kiểu dữ liệu (kiểu mong muốn là Long)"
            message = fieldName + ": " + Translator.getMessage("error.input.type_mismatch", locale)
                    + " (" + Translator.getMessage("error.input.expected", locale) + ": " + targetType + ")";

            // Đổi tiêu đề lỗi thành lỗi Body
            errorTitleKey = "error.bad_body_request";
        }
        // 4. KIỂM TRA LỖI THIẾU HEADER (Logic cũ của bạn)
        else if (message != null && message.contains("'")) {
            String headerName = message.substring(message.indexOf("'") + 1, message.lastIndexOf("'"));
            message = headerName + ": " + Translator.getMessage("error.input.required", locale);
            errorTitleKey = "error.bad_header_request";
        }

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                exchange,
                message,
                Translator.getMessage(errorTitleKey, locale)
        );
    }

    // --- 5. CONSTRAINT: Bắt lỗi @NotBlank, @NotNull trực tiếp trên tham số Controller ---
    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(
            jakarta.validation.ConstraintViolationException ex,
            ServerWebExchange exchange) {

        // Lấy lỗi đầu tiên để xử lý
        var violation = ex.getConstraintViolations().iterator().next();

        // Lấy tên trường (ví dụ: clientMessageId)
        String propertyPath = violation.getPropertyPath().toString();
        String fieldName = propertyPath.substring(propertyPath.lastIndexOf('.') + 1);

        // Lấy key thông báo lỗi (ví dụ: error.input.blank)
        String messageKey = violation.getMessage();

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                exchange,
                fieldName + ": " + Translator.toLocale(messageKey, exchange),
                Translator.toLocale("error.bad_header_request", exchange)
        );
    }

}
