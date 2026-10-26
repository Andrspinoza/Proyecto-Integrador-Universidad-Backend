package com.utp.quesale.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.model.Universidad;
import java.time.LocalDateTime;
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
class ParticipacionControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UniversidadDao universidades;

    private SesionPrueba ana;
    private SesionPrueba luis;
    private SesionPrueba rosa;
    private long meetupId;

    @BeforeEach
    void datos() throws Exception {
        Universidad utp = new Universidad();
        utp.setNombre("Universidad Tecnologica del Peru");
        utp.setDominioCorreo("utp.edu.pe");
        utp = universidades.guardar(utp);
        ana = SesionPrueba.registrar(mvc, utp.getId(), "ana@utp.edu.pe");
        luis = SesionPrueba.registrar(mvc, utp.getId(), "luis@utp.edu.pe");
        rosa = SesionPrueba.registrar(mvc, utp.getId(), "rosa@utp.edu.pe");
        String cuerpo = """
                {"titulo":"Estudio","descripcion":"x","tipo":"ACADEMICO","fechaHora":"%s","lugar":"Biblioteca",
                 "cupoMaximo":2}
                """.formatted(LocalDateTime.now().plusDays(2).withNano(0));
        String json = mvc.perform(post("/api/v1/meetups").header("Authorization", ana.autorizacion())
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andReturn().getResponse()
                .getContentAsString();
        meetupId = ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private long solicitar(SesionPrueba sesion) throws Exception {
        String json = mvc.perform(post("/api/v1/meetups/" + meetupId + "/participaciones")
                        .header("Authorization", sesion.autorizacion()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("SOLICITADA"))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    @Test
    void solicitarRequiereToken() throws Exception {
        mvc.perform(post("/api/v1/meetups/" + meetupId + "/participaciones")).andExpect(status().isUnauthorized());
    }

    @Test
    void elOrganizadorNoPuedeSolicitarEnSuMeetup() throws Exception {
        mvc.perform(post("/api/v1/meetups/" + meetupId + "/participaciones")
                .header("Authorization", ana.autorizacion())).andExpect(status().isConflict());
    }

    @Test
    void noSePuedeSolicitarDosVeces() throws Exception {
        solicitar(luis);

        mvc.perform(post("/api/v1/meetups/" + meetupId + "/participaciones")
                .header("Authorization", luis.autorizacion())).andExpect(status().isConflict());
    }

    @Test
    void elOrganizadorApruebaYElMeetupMuestraLosConfirmados() throws Exception {
        long participacion = solicitar(luis);

        mvc.perform(post("/api/v1/participaciones/" + participacion + "/aprobar")
                        .header("Authorization", ana.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));
        mvc.perform(get("/api/v1/meetups/" + meetupId).header("Authorization", luis.autorizacion()))
                .andExpect(jsonPath("$.confirmados").value(1))
                .andExpect(jsonPath("$.miParticipacion").value("CONFIRMADA"));
    }

    @Test
    void unNoOrganizadorNoPuedeResolverSolicitudes() throws Exception {
        long participacion = solicitar(luis);

        mvc.perform(post("/api/v1/participaciones/" + participacion + "/aprobar")
                .header("Authorization", rosa.autorizacion())).andExpect(status().isForbidden());
    }

    @Test
    void elOrganizadorRechazaUnaSolicitud() throws Exception {
        long participacion = solicitar(luis);

        mvc.perform(post("/api/v1/participaciones/" + participacion + "/rechazar")
                        .header("Authorization", ana.autorizacion()))
                .andExpect(jsonPath("$.estado").value("RECHAZADA"));
    }

    @Test
    void respetaElCupoMaximoAlAprobar() throws Exception {
        long a = solicitar(luis);
        long b = solicitar(rosa);
        SesionPrueba extra = SesionPrueba.registrar(mvc, universidades.listar().get(0).getId(), "eva@utp.edu.pe");
        long c = solicitar(extra);

        mvc.perform(post("/api/v1/participaciones/" + a + "/aprobar").header("Authorization", ana.autorizacion()))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/participaciones/" + b + "/aprobar").header("Authorization", ana.autorizacion()))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/participaciones/" + c + "/aprobar").header("Authorization", ana.autorizacion()))
                .andExpect(status().isConflict());
    }

    @Test
    void elParticipanteSeRetiraYAparecenSusMeetups() throws Exception {
        solicitar(luis);

        mvc.perform(get("/api/v1/participaciones/mias").header("Authorization", luis.autorizacion()))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(delete("/api/v1/meetups/" + meetupId + "/participaciones/yo")
                        .header("Authorization", luis.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RETIRADA"));
        mvc.perform(get("/api/v1/participaciones/mias").header("Authorization", luis.autorizacion()))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void soloElOrganizadorVeLosParticipantes() throws Exception {
        solicitar(luis);

        mvc.perform(get("/api/v1/meetups/" + meetupId + "/participantes").header("Authorization", luis.autorizacion()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/meetups/" + meetupId + "/participantes").header("Authorization", ana.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].estado").value("SOLICITADA"));
    }
}
