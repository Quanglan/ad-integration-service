package com.adminportal.integration.service;

import com.adminportal.integration.client.AdminPortalClient;
import com.adminportal.integration.config.properties.AdminPortalProperties;
import com.adminportal.integration.dto.request.AuthBodyDTO;
import com.adminportal.integration.dto.request.AuthHeaderDTO;
import com.adminportal.integration.dto.response.AuthResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AdminPortalClient adminPortalClient;
    private final AdminPortalProperties props;

    public Mono<AuthResponseDTO> authorize(AuthHeaderDTO headers, AuthBodyDTO body) {
        // Lấy path trực tiếp từ props

        String authPath = props.getApi().getAuthPath();
        return adminPortalClient.postAuthorize(headers, body, authPath);

/*
        // Thay vì gọi WebClient, trả về 1 JSON mẫu do chưa connect đc admin portal
        ObjectMapper mapper = new ObjectMapper();
        JsonNode mockResponse = mapper.createObjectNode()
                .put("status", 1)
                .put("message", "Mock success data");
        return Mono.just(mockResponse);

 */
    }
}