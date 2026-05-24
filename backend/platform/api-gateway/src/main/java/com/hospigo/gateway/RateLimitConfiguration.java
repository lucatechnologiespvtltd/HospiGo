package com.hospigo.gateway;

import java.net.InetSocketAddress;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimitConfiguration {
    @Bean
    public KeyResolver userOrIpKeyResolver() {
        return exchange -> {
            String subject = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if (subject != null && !subject.isBlank()) {
                return Mono.just(subject);
            }
            InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();
            String ip = remoteAddress == null ? "anonymous" : remoteAddress.getAddress().getHostAddress();
            return Mono.just(ip);
        };
    }
}
