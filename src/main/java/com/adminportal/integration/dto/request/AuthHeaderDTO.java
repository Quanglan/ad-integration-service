package com.adminportal.integration.dto.request;

public record AuthHeaderDTO(

        String clientTime,

        String clientMessageId,

        String clientLocale,

        String Authorization
) {}