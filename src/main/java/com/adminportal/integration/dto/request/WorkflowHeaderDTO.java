package com.adminportal.integration.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WorkflowHeaderDTO(

        String clientTime,

        String clientMessageId,

        String clientLocale,

        @JsonProperty("X-Internal-Token") // Jackson sẽ dùng tên này khi convert sang Map/JSON
        String XInternalToken,

        String Authorization
) {}