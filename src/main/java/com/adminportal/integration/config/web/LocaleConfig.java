package com.adminportal.integration.config.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.SimpleLocaleContext;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.i18n.AcceptHeaderLocaleContextResolver;
import org.springframework.web.server.i18n.LocaleContextResolver;

import java.util.Locale;

@Configuration

public class LocaleConfig {

    @Bean
    public ResourceBundleMessageSource messageSource() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        // Tìm file tại src/main/resources/messages/messages_vi.properties
        source.setBasenames("messages/messages");
        source.setDefaultEncoding("UTF-8");
        source.setUseCodeAsDefaultMessage(true);
        // THÊM DÒNG NÀY: Ngăn việc tự động lấy tiếng Việt từ máy tính
        source.setFallbackToSystemLocale(false);
        return source;
    }

    @Bean(name = "localeContextResolver")
    public LocaleContextResolver localeContextResolver() {
        return new CustomLocaleContextResolver();
    }

    private static class CustomLocaleContextResolver extends AcceptHeaderLocaleContextResolver {
        @Override
        public LocaleContext resolveLocaleContext(ServerWebExchange exchange) {
            String clientLocale = exchange.getRequest().getHeaders().getFirst("clientLocale");

            // Log này CHẮC CHẮN phải chạy nếu bean được nhận
            //System.out.println(">>> LOG: Header clientLocale = " + clientLocale);

            Locale targetLocale = new Locale("vi", "VN");
            if (clientLocale != null && !clientLocale.isEmpty()) {
                try {
                    targetLocale = org.springframework.util.StringUtils.parseLocaleString(clientLocale);
                } catch (Exception e) {
                    System.out.println(">>> LOG: Parse error, fallback to vi_VN");
                }
            }

            // Quan trọng: Phải lưu vào Attributes
            exchange.getAttributes().put("RESOLVED_LOCALE", targetLocale);
            return new SimpleLocaleContext(targetLocale);
        }
    }
}