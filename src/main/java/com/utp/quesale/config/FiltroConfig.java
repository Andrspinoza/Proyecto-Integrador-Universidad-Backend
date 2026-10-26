package com.utp.quesale.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * Registra los filtros propios de la aplicación.
 */
@Configuration
public class FiltroConfig {

    /**
     * Registra el filtro de identificador de petición con la mayor prioridad.
     *
     * @return registro del filtro
     */
    @Bean
    public FilterRegistrationBean<RequestIdFilter> requestIdFilter() {
        FilterRegistrationBean<RequestIdFilter> registro = new FilterRegistrationBean<>(new RequestIdFilter());
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registro;
    }
}
