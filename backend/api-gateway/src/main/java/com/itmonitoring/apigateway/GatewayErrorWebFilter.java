package com.itmonitoring.apigateway;

import java.net.ConnectException;
import java.time.Instant;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GatewayErrorWebFilter implements WebFilter {

    private static final Logger log = LoggerFactory.getLogger(GatewayErrorWebFilter.class);
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        return chain.filter(exchange).onErrorResume(error -> writeError(exchange, error));
    }

    private Mono<Void> writeError(ServerWebExchange exchange, Throwable error) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(error);
        }

        HttpStatus status = resolveStatus(error);
        String message = resolveMessage(error, status);
        if (status.is5xxServerError()) {
            log.warn("Gateway request failed: method={} path={} status={}",
                    exchange.getRequest().getMethod(), exchange.getRequest().getURI().getRawPath(), status.value(), error);
        }

        GatewayErrorResponse body = new GatewayErrorResponse(
                Instant.now().toString(), status.value(), status.getReasonPhrase(), message,
                exchange.getRequest().getURI().getRawPath());
        byte[] bytes;
        try {
            bytes = mapper.writeValueAsBytes(body);
        } catch (RuntimeException serializationError) {
            return Mono.error(serializationError);
        }

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(bytes)));
    }

    private HttpStatus resolveStatus(Throwable error) {
        if (error instanceof ResponseStatusException responseStatusException) {
            return HttpStatus.valueOf(responseStatusException.getStatusCode().value());
        }
        if (hasCause(error, TimeoutException.class)) {
            return HttpStatus.GATEWAY_TIMEOUT;
        }
        if (error instanceof WebClientRequestException || hasCause(error, ConnectException.class)) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private String resolveMessage(Throwable error, HttpStatus status) {
        if (error instanceof ResponseStatusException responseStatusException
                && responseStatusException.getReason() != null) {
            return responseStatusException.getReason();
        }
        if (status == HttpStatus.SERVICE_UNAVAILABLE) {
            return "Downstream service is unavailable";
        }
        if (status == HttpStatus.GATEWAY_TIMEOUT) {
            return "Downstream service timed out";
        }
        return status.is5xxServerError() ? "Gateway request failed" : status.getReasonPhrase();
    }

    private boolean hasCause(Throwable error, Class<? extends Throwable> type) {
        Throwable cause = error.getCause();
        while (cause != null && cause != error) {
            if (type.isInstance(cause)) {
                return true;
            }
            error = cause;
            cause = error.getCause();
        }
        return false;
    }
}
