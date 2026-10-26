package com.utp.quesale.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestIdFilterTest {

    private final RequestIdFilter filtro = new RequestIdFilter();

    @Test
    void generaUnIdYLoAgregaALaRespuestaCuandoLaPeticionNoTraeUno() throws Exception {
        MockHttpServletResponse respuesta = new MockHttpServletResponse();

        filtro.doFilter(new MockHttpServletRequest(), respuesta, new MockFilterChain());

        assertThat(respuesta.getHeader(RequestIdFilter.CABECERA)).isNotBlank();
    }

    @Test
    void respetaElIdRecibidoCuandoEsValido() throws Exception {
        MockHttpServletRequest peticion = new MockHttpServletRequest();
        peticion.addHeader(RequestIdFilter.CABECERA, "abc-123");
        MockHttpServletResponse respuesta = new MockHttpServletResponse();

        filtro.doFilter(peticion, respuesta, new MockFilterChain());

        assertThat(respuesta.getHeader(RequestIdFilter.CABECERA)).isEqualTo("abc-123");
    }

    @Test
    void descartaUnIdConCaracteresPeligrososParaElLog() throws Exception {
        MockHttpServletRequest peticion = new MockHttpServletRequest();
        peticion.addHeader(RequestIdFilter.CABECERA, "falso\nINFO inyectado");
        MockHttpServletResponse respuesta = new MockHttpServletResponse();

        filtro.doFilter(peticion, respuesta, new MockFilterChain());

        assertThat(respuesta.getHeader(RequestIdFilter.CABECERA))
                .isNotBlank()
                .doesNotContain("\n", " ");
    }

    @Test
    void publicaElIdEnElMdcSoloDuranteLaPeticion() throws Exception {
        AtomicReference<String> durante = new AtomicReference<>();
        MockFilterChain cadena = new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest req, jakarta.servlet.ServletResponse res) {
                durante.set(MDC.get(RequestIdFilter.CLAVE_MDC));
            }
        };

        filtro.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), cadena);

        assertThat(durante.get()).isNotBlank();
        assertThat(MDC.get(RequestIdFilter.CLAVE_MDC)).isNull();
    }
}
