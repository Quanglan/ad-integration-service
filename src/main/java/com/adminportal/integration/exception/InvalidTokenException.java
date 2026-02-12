package com.adminportal.integration.exception;

public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }

    // Bạn có thể thêm constructor này nếu muốn bọc (wrap) một exception gốc khác
    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}
