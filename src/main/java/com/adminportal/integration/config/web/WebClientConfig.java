package com.adminportal.integration.config.web;

import com.adminportal.integration.config.properties.AdminPortalProperties;
import io.netty.channel.ChannelOption;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import java.time.Duration;

@Configuration
@EnableConfigurationProperties(AdminPortalProperties.class)
@RequiredArgsConstructor
public class WebClientConfig {

    private final AdminPortalProperties props;

    @Bean
    public WebClient adminPortalWebClient(WebClient.Builder builder) {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, props.getTimeout().getConnect())
                .responseTimeout(Duration.ofMillis(props.getTimeout().getRead()));

        return builder
                .baseUrl(props.getApi().getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
