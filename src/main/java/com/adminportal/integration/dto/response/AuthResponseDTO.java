package com.adminportal.integration.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthResponseDTO(
        Integer status,
        Long duration,
        String path,
        String responseTime,
        String clientTime,
        String clientMessageId,
        AuthData data
) {
    public record AuthData(
            String accessToken,
            String tokenType,
            String refreshToken,
            Object expiresIn,
            List<String> scope,
            List<UserRole> roles,
            String username,
            String displayName,
            String clientIp,
            String csrfToken,
            Object group,
            List<CifPackage> cifPackages
    ) {}

    public record UserRole(
            String cif,
            List<String> permission,
            String roleName,
            Boolean disbursementConsulting
    ) {}

    public record CifPackage(
            String cif,
            PackageDetail packageDetail
    ) {}

    public record PackageDetail(
            String packageCode,
            String packageName,
            BigDecimal dailyLimit,
            String describe,
            List<Product> products
    ) {}

    public record Product(
            String productCode,
            String productName,
            BigDecimal dailyLimit,
            List<Service> services
    ) {}

    public record Service(
            String serviceCode,
            String serviceName,
            BigDecimal dailyLimit,
            BigDecimal transLimit,
            List<Feature> features
    ) {}

    public record Feature(
            String featureCode,
            String featureName,
            BigDecimal dailyLimit,
            BigDecimal transLimit,
            List<Function> functions
    ) {}

    public record Function(
            String functionCode,
            String functionName,
            BigDecimal dailyLimit,
            BigDecimal transLimit
    ) {}
}
