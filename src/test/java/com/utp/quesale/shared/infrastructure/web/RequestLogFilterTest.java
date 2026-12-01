package com.utp.quesale.shared.infrastructure.web;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class RequestLogFilterTest {

    private final RequestLogFilter filter = new RequestLogFilter();

    private String run(String received, AtomicReference<String> duringRequest) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/universities");
        if (received != null) request.addHeader(RequestLogFilter.HEADER, received);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> duringRequest.set(MDC.get(RequestLogFilter.MDC_KEY));
        filter.doFilter(request, response, chain);
        return response.getHeader(RequestLogFilter.HEADER);
    }

    @Test
    @DisplayName("Genera un identificador, lo deja disponible en los logs y lo limpia al terminar")
    void createsAndCleansRequestId() throws Exception {
        AtomicReference<String> during = new AtomicReference<>();

        String header = run(null, during);

        assertNotNull(header);
        assertEquals(header, during.get());
        assertNull(MDC.get(RequestLogFilter.MDC_KEY));
    }

    @Test
    @DisplayName("Respeta un identificador válido y reemplaza uno con caracteres peligrosos")
    void keepsOnlySafeIds() throws Exception {
        assertEquals("abcd-1234-efgh", run("abcd-1234-efgh", new AtomicReference<>()));
        assertNotEquals("mal id\nFALSO", run("mal id\nFALSO", new AtomicReference<>()));
    }
}
