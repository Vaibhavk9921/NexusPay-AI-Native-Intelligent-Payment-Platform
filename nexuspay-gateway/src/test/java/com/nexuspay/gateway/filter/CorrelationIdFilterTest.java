package com.nexuspay.gateway.filter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import reactor.core.publisher.Mono;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    private String run(MockServerHttpRequest request, MockServerWebExchange[] holder) {
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        holder[0] = exchange;
        AtomicReference<String> seen = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            seen.set(ex.getRequest().getHeaders().getFirst(CorrelationIdFilter.HEADER));
            return Mono.empty();
        };
        filter.filter(exchange, chain).block();
        return seen.get();
    }

    @Test
    void generatesIdWhenMissing() {
        MockServerWebExchange[] ex = new MockServerWebExchange[1];
        String seen = run(MockServerHttpRequest.get("/x").build(), ex);
        assertThat(seen).isNotBlank();
        assertThat(ex[0].getResponse().getHeaders().getFirst(CorrelationIdFilter.HEADER)).isEqualTo(seen);
    }

    @Test
    void keepsValidClientId() {
        MockServerWebExchange[] ex = new MockServerWebExchange[1];
        String seen = run(MockServerHttpRequest.get("/x")
                .header(CorrelationIdFilter.HEADER, "abc12345-def").build(), ex);
        assertThat(seen).isEqualTo("abc12345-def");
    }

    @Test
    void replacesUnsafeClientId() {
        MockServerWebExchange[] ex = new MockServerWebExchange[1];
        String seen = run(MockServerHttpRequest.get("/x")
                .header(CorrelationIdFilter.HEADER, "bad id with spaces").build(), ex);
        assertThat(seen).isNotEqualTo("bad id with spaces").matches("^[A-Za-z0-9-]{36}$");
    }
}