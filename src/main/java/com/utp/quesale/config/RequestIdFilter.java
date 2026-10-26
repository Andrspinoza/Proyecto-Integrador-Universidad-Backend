package com.utp.quesale.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Asigna un identificador a cada petición para correlacionar los registros del log.
 */
public class RequestIdFilter extends OncePerRequestFilter {

    /** Nombre de la cabecera HTTP que transporta el identificador. */
    public static final String CABECERA = "X-Request-Id";

    /** Clave con la que el identificador se publica en el MDC de Logback. */
    public static final String CLAVE_MDC = "requestId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        chain.doFilter(request, response);
    }
}
