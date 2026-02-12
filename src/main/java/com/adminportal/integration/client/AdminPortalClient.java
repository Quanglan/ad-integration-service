package com.adminportal.integration.client;

import com.adminportal.integration.dto.request.AuthBodyDTO;
import com.adminportal.integration.dto.request.AuthHeaderDTO;
import com.adminportal.integration.dto.request.WorkflowBodyDTO;
import com.adminportal.integration.dto.request.WorkflowHeaderDTO;
import com.adminportal.integration.dto.response.AuthResponseDTO;
import com.adminportal.integration.dto.response.WorkflowResponseDTO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminPortalClient {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public Mono<AuthResponseDTO> postAuthorize(AuthHeaderDTO headers, AuthBodyDTO body, String authPath) {
        // 1. Chuyển Header record sang Map (giữ nguyên logic cũ của bạn)
        Map<String, String> headerMap = objectMapper.convertValue(headers,
                new TypeReference<Map<String, String>>() {});

        // 2. Chuyển Body record sang MultiValueMap để gửi dạng form-data
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        Map<String, String> bodyMap = objectMapper.convertValue(body,
                new TypeReference<Map<String, String>>() {});
        formData.setAll(bodyMap);

        // Log Header và Body (Body log dạng Map cho giống form-data)
        log.debug(">>> CALLING ADMIN_PORTAL (FORM-DATA) | Path: {} | Authorization: {}", authPath, headers.Authorization());
        try {
            String flatHeaders = objectMapper.writeValueAsString(headerMap);
            String flatBody = objectMapper.writeValueAsString(bodyMap);
            log.info(">>> CALLING_HEADER_ADMIN_PORTAL: {}", flatHeaders);
            log.info(">>> CALLING_BODY_ADMIN_PORTAL (FORM): {}", flatBody);
        } catch (Exception e) {
            log.warn("Could not log request details", e);
        }

        return webClient.post()
                .uri(authPath)
                // Cấu hình Content-Type là form-urlencoded
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .headers(h -> h.setAll(headerMap))
                // Sử dụng BodyInserters.fromFormData để gửi form-data
                .body(BodyInserters.fromFormData(formData))
                .retrieve()
                .onStatus(HttpStatusCode::isError, clientResponse ->
                        clientResponse.bodyToMono(JsonNode.class)
                                .flatMap(errorNode -> {
                                    String msg = errorNode.has("message") ? errorNode.get("message").asText() : errorNode.toString();
                                    return Mono.error(new RuntimeException("Admin Portal Error: " + msg));
                                })
                )
                .bodyToMono(AuthResponseDTO.class);
    }

    public Mono<WorkflowResponseDTO> postWorkflow(WorkflowHeaderDTO headers, WorkflowBodyDTO body, String workflowPath) {
        // Cách 1: Tự động chuyển toàn bộ record sang Map
        Map<String, String> headerMap = objectMapper.convertValue(headers,
                new TypeReference<Map<String, String>>() {});

        // Thêm dòng này để đối soát với log của TransactionLoggingFilter
        log.debug(">>> CALLING ADMIN_PORTAL | Path: {} | Authorization: {}", workflowPath, headers.Authorization());

        // Log Header và Body
        try {
            // Biến toàn bộ thành JSON String để log ra 1 dòng duy nhất
            String flatHeaders = objectMapper.writeValueAsString(headerMap);
            String flatBody = objectMapper.writeValueAsString(body);

            log.info(">>> CALLING_HEADER_ADMIN_PORTAL: {}", flatHeaders);
            log.info(">>> CALLING_BODY_ADMIN_PORTAL: {}", flatBody);

        } catch (Exception e) {
            log.warn("Could not log request details in flat JSON format", e);
        }

        return webClient.post()
                .uri(workflowPath)
                .headers(h -> h.setAll(headerMap)) // Đẩy toàn bộ Map vào Header
                .bodyValue(body)
                .retrieve()
                .onStatus(HttpStatusCode::isError, clientResponse ->
                        clientResponse.bodyToMono(JsonNode.class) // Đọc lỗi dưới dạng JsonNode để parse thông tin nếu cần
                                .flatMap(errorNode -> {
                                    String msg = errorNode.has("message") ? errorNode.get("message").asText() : errorNode.toString();
                                    return Mono.error(new RuntimeException("Admin Portal Error: " + msg));
                                })
                )
                .bodyToMono(WorkflowResponseDTO.class);
    }
}