package com.adminportal.integration.controller;

import com.adminportal.integration.dto.request.AuthBodyDTO;
import com.adminportal.integration.dto.request.AuthHeaderDTO;
import com.adminportal.integration.dto.request.WorkflowBodyDTO;
import com.adminportal.integration.dto.request.WorkflowHeaderDTO;
import com.adminportal.integration.dto.response.AuthResponseDTO;
import com.adminportal.integration.dto.response.WorkflowResponseDTO;
import com.adminportal.integration.service.AuthService;
import com.adminportal.integration.service.WorkflowService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@Validated
@RequiredArgsConstructor
public class GatewayController {

    private final AuthService authService;
    private final WorkflowService workflowService;

    @PostMapping("/v1.0/authorization")
    public Mono<ResponseEntity<AuthResponseDTO>> handleAuthorize(
            @RequestHeader("clientTime") @NotBlank(message = "error.input.blank") String clientTime,
            @RequestHeader("clientMessageId") @NotBlank(message = "error.input.blank") String clientMessageId,
            @RequestHeader(value = "clientLocale", required = false) String clientLocale,
            @Valid @RequestBody AuthBodyDTO inputBody,
            ServerWebExchange exchange) { // dùng thay thế Authorization giúp ko hiện thừa trên swagger

        // 1. Lấy authorization từ exchange (không hiện lên Swagger Parameter)
        String authorization = exchange.getRequest().getHeaders().getFirst(org.springframework.http.HttpHeaders.AUTHORIZATION);

        // 2. Đóng gói vào AuthHeaderDTO
        AuthHeaderDTO inputHeader = new AuthHeaderDTO(
                clientTime,
                clientMessageId,
                clientLocale,
                authorization
        );

        // Kiểm tra nghiệp vụ Token đã được tự động ở AuthenticationFilter rồi

        // 3. Nếu Token chuẩn, mới gọi xuống Service để kết nối Admin Portal
        return authService.authorize(inputHeader, inputBody)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/v1.0/matrix/workflow")
    public Mono<ResponseEntity<WorkflowResponseDTO>> handleWorkflow(
            @RequestHeader("clientTime") @NotBlank(message = "error.input.blank") String clientTime,
            @RequestHeader("clientMessageId") @NotBlank(message = "error.input.blank") String clientMessageId,
            @RequestHeader(value = "clientLocale", required = false) String clientLocale,
            @RequestHeader("X-Internal-Token") @NotBlank(message = "error.input.blank") String xInternalToken, // Thêm header bắt buộc mới
            @Valid @RequestBody WorkflowBodyDTO inputBody, // Dùng record mới bạn vừa tạo
            ServerWebExchange exchange) {

        // 1. Lấy Authorization từ exchange (giúp ẩn khỏi Swagger như bạn muốn)
        String authorization = exchange.getRequest().getHeaders().getFirst(org.springframework.http.HttpHeaders.AUTHORIZATION);

        // 2. Đóng gói vào AuthHeaderDTO (sử dụng @JsonProperty đã bàn để map X-Internal-Token)
        WorkflowHeaderDTO inputHeader = new WorkflowHeaderDTO(
                clientTime,
                clientMessageId,
                clientLocale,
                xInternalToken,
                authorization
        );

        // Kiểm tra nghiệp vụ Token đã được tự động ở AuthenticationFilter rồi

        // 3. Nếu Token chuẩn, mới gọi xuống Service để kết nối Admin Portal
        return workflowService.workflow(inputHeader, inputBody)
                //.map(result -> (JsonNode) result)
                .map(ResponseEntity::ok);
    }
}