package com.adminportal.integration.service;

import com.adminportal.integration.client.AdminPortalClient;
import com.adminportal.integration.config.properties.AdminPortalProperties;
import com.adminportal.integration.dto.request.WorkflowBodyDTO;
import com.adminportal.integration.dto.request.WorkflowHeaderDTO;
import com.adminportal.integration.dto.response.WorkflowResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final AdminPortalClient adminPortalClient;
    private final AdminPortalProperties props;

    public Mono<WorkflowResponseDTO> workflow(WorkflowHeaderDTO headers, WorkflowBodyDTO body) {
        // Lấy path trực tiếp từ props

        String workflowPath = props.getApi().getWorkflowPath();
        return adminPortalClient.postWorkflow(headers, body, workflowPath);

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
