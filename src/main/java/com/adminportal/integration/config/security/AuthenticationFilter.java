package com.adminportal.integration.config.security;

import com.adminportal.integration.util.Translator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.*;

@Component
@Order(-1)
public class AuthenticationFilter implements WebFilter {
    //private final TokenService tokenService;
    private static final List<String> WHITELIST = List.of("/v3/api-docs", "/swagger-ui", "/webjars");

   // public AuthenticationFilter(TokenService tokenService) { this.tokenService = tokenService; }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (WHITELIST.stream().anyMatch(path::startsWith)) return chain.filter(exchange);

        String authHeader = exchange.getRequest().getHeaders().getFirst(org.springframework.http.HttpHeaders.AUTHORIZATION);
        if (authHeader == null)
            return handleFilterException(exchange, "error.input.required", "Authorization", "error.bad_header_request");

        if (authHeader.trim().isEmpty())
            return handleFilterException(exchange, "error.input.blank", "Authorization", "error.bad_header_request");

//        try {
//            tokenService.validateToken(authHeader);
//        } catch (InvalidTokenException ex) {
//            return handleFilterException(exchange, ex.getMessage(), null, "error.invalid_token");
//        }

        return chain.filter(exchange);
    }

    private Mono<Void> handleFilterException(ServerWebExchange exchange, String messageKey, String fieldName, String errorKey) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.BAD_REQUEST);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Locale locale = Optional.ofNullable(exchange.getRequest().getHeaders().getFirst("clientLocale"))
                .map(org.springframework.util.StringUtils::parseLocaleString)
                .orElse(new Locale("vi", "VN"));

        String translatedMessage = Translator.getMessage(messageKey, locale);
        String errorTitle = Translator.getMessage(errorKey, locale);

        Map<String, Object> errorBody = new LinkedHashMap<>();
        errorBody.put("timestamp", LocalDateTime.now().toString());
        errorBody.put("message", (fieldName != null) ? fieldName + ": " + translatedMessage : translatedMessage);
        errorBody.put("error", errorTitle);
        errorBody.put("status", 400);
        errorBody.put("path", exchange.getRequest().getPath().value());

        try {
            byte[] bytes = new ObjectMapper().writeValueAsBytes(errorBody);
            return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
        } catch (Exception e) { return Mono.error(e); }
    }
}
