package com.utp.quesale.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Apoyo de las pruebas de controlador: registra estudiantes y entrega su token y su identificador.
 */
final class SesionPrueba {

    private final String token;
    private final long estudianteId;

    private SesionPrueba(String token, long estudianteId) {
        this.token = token;
        this.estudianteId = estudianteId;
    }

    static SesionPrueba registrar(MockMvc mvc, Long universidadId, String correo) throws Exception {
        String cuerpo = """
                {"correo":"%s","password":"Clave1234","nombres":"Prueba","apellidos":"Uno","universidadId":%d}
                """.formatted(correo, universidadId);
        String json = mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(json, "$.token");
        Number id = JsonPath.read(json, "$.usuario.estudianteId");
        return new SesionPrueba(token, id.longValue());
    }

    String autorizacion() {
        return "Bearer " + token;
    }

    long id() {
        return estudianteId;
    }
}
