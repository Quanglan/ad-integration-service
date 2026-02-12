package com.adminportal.integration.util;

import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.Locale;

@Component
public class Translator {
    private static ResourceBundleMessageSource messageSource;

    public Translator(ResourceBundleMessageSource messageSource) {
        Translator.messageSource = messageSource;
    }

    public static String getMessage(String code, Locale locale) {
        try {
            return messageSource.getMessage(code, null, locale);
        } catch (Exception e) {
            return code;
        }
    }

    public static String toLocale(String code, ServerWebExchange exchange) {
        Locale locale = exchange.getAttributeOrDefault("RESOLVED_LOCALE", new Locale("vi", "VN"));
        return getMessage(code, locale);
    }
}
