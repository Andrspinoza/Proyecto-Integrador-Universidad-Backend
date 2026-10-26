package com.utp.quesale;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest
class QuesaleApplicationTest {

    @Autowired
    private ApplicationContext contexto;

    @Test
    void elContextoArrancaConLosFiltrosRegistrados() {
        assertThat(contexto.getBean("requestIdFilter")).isNotNull();
    }
}
