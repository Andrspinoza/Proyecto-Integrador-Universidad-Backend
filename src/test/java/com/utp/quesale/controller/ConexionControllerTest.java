package com.utp.quesale.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.model.Universidad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ConexionControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UniversidadDao universidades;

    private SesionPrueba ana;
    private SesionPrueba luis;

    @BeforeEach
    void datos() throws Exception {
        Universidad utp = new Universidad();
        utp.setNombre("Universidad Tecnologica del Peru");
        utp.setDominioCorreo("utp.edu.pe");
        utp = universidades.guardar(utp);
        ana = SesionPrueba.registrar(mvc, utp.getId(), "ana@utp.edu.pe");
        luis = SesionPrueba.registrar(mvc, utp.getId(), "luis@utp.edu.pe");
    }

    private long solicitar(SesionPrueba desde, long haciaId) throws Exception {
        String json = mvc.perform(post("/api/v1/conexiones").header("Authorization", desde.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"destinatarioId\":" + haciaId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    @Test
    void solicitarRequiereToken() throws Exception {
        mvc.perform(post("/api/v1/conexiones").contentType(MediaType.APPLICATION_JSON)
                .content("{\"destinatarioId\":1}")).andExpect(status().isUnauthorized());
    }

    @Test
    void noSePuedeSolicitarAUnoMismo() throws Exception {
        mvc.perform(post("/api/v1/conexiones").header("Authorization", ana.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"destinatarioId\":" + ana.id() + "}"))
                .andExpect(status().isConflict());
    }

    @Test
    void rechazaUnaSolicitudSinDestinatario() throws Exception {
        mvc.perform(post("/api/v1/conexiones").header("Authorization", ana.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void elDestinatarioAceptaYAmbosQuedanComoContactos() throws Exception {
        long conexion = solicitar(ana, luis.id());

        mvc.perform(get("/api/v1/conexiones/recibidas").header("Authorization", luis.autorizacion()))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].estudianteId").value(ana.id()));
        mvc.perform(get("/api/v1/conexiones/enviadas").header("Authorization", ana.autorizacion()))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(post("/api/v1/conexiones/" + conexion + "/aceptar").header("Authorization", luis.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACEPTADA"));
        mvc.perform(get("/api/v1/conexiones").header("Authorization", ana.autorizacion()))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].estudianteId").value(luis.id()));
        mvc.perform(get("/api/v1/conexiones").header("Authorization", luis.autorizacion()))
                .andExpect(jsonPath("$[0].estudianteId").value(ana.id()));
    }

    @Test
    void soloElDestinatarioPuedeAceptar() throws Exception {
        long conexion = solicitar(ana, luis.id());

        mvc.perform(post("/api/v1/conexiones/" + conexion + "/aceptar").header("Authorization", ana.autorizacion()))
                .andExpect(status().isForbidden());
    }

    @Test
    void elDestinatarioRechazaYNoPuedeHaberDosSolicitudesPendientes() throws Exception {
        long conexion = solicitar(ana, luis.id());

        mvc.perform(post("/api/v1/conexiones").header("Authorization", luis.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"destinatarioId\":" + ana.id() + "}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/conexiones/" + conexion + "/rechazar").header("Authorization", luis.autorizacion()))
                .andExpect(jsonPath("$.estado").value("RECHAZADA"));
    }

    @Test
    void elSolicitantePuedeCancelarSuSolicitud() throws Exception {
        long conexion = solicitar(ana, luis.id());

        mvc.perform(post("/api/v1/conexiones/" + conexion + "/cancelar").header("Authorization", luis.autorizacion()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/conexiones/" + conexion + "/cancelar").header("Authorization", ana.autorizacion()))
                .andExpect(jsonPath("$.estado").value("CANCELADA"));
    }
}
