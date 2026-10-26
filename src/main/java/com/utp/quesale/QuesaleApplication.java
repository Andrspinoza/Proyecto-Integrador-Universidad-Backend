package com.utp.quesale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API de ¿Qué sale?.
 */
@SpringBootApplication
public class QuesaleApplication {

    /**
     * Inicia la aplicación.
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        SpringApplication.run(QuesaleApplication.class, args);
    }
}
