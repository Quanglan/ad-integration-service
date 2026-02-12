package com.adminportal.integration.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "admin-portal")
@Data // Hoặc dùng record nếu bạn thích, nhưng class thường dễ dùng với Spring Boot Properties hơn
public class AdminPortalProperties {
    private Api api = new Api();
    private Timeout timeout = new Timeout();

    @Data
    public static class Api {
        private String baseUrl;
        private String authPath;
        private String workflowPath;
    }

    @Data
    public static class Timeout {
        private int connect;
        private int read;
    }
}
