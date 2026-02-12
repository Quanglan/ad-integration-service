package com.adminportal.integration.service;

import com.adminportal.integration.exception.InvalidTokenException;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    public void validateToken(String authHeader) {
        // Nếu không có tiền tố Bearer hoặc rỗng
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new InvalidTokenException("error.token.invalid_format");
        }

        String token = authHeader.substring(7);
        // Giả sử kiểm tra logic JWT ở đây
        if (isExpired(token)) {
            throw new InvalidTokenException("error.token.expired");
        }
    }
    private boolean isExpired(String token) {
        // Tạm thời trả về false để test, sau này bạn dùng thư viện JWT để check
        return false;
    }
}
