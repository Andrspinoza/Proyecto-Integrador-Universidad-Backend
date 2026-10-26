package com.utp.quesale.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class MeetupControllerTest {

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

    private String cuerpo(LocalDateTime fecha, int cupo) {
        return """
                {"titulo":"Estudio de calculo","descripcion":"Repaso","tipo":"ACADEMICO","fechaHora":"%s",
                 "lugar":"Biblioteca","cupoMaximo":%d}
                """.formatted(fecha.withNano(0), cupo);
    }

    private long crear(SesionPrueba sesion) throws Exception {
        String json = mvc.perform(post("/api/v1/meetups").header("Authorization", sesion.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo(LocalDateTime.now().plusDays(2), 5)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    @Test
    void crearRequiereToken() throws Exception {
        mvc.perform(post("/api/v1/meetups").contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo(LocalDateTime.now().plusDays(2), 5))).andExpect(status().isUnauthorized());
    }

    @Test
    void creaUnMeetupYDevuelveSuOrganizador() throws Exception {
        mvc.perform(post("/api/v1/meetups").header("Authorization", ana.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo(LocalDateTime.now().plusDays(2), 5)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PROGRAMADO"))
                .andExpect(jsonPath("$.esOrganizador").value(true))
                .andExpect(jsonPath("$.confirmados").value(0));
    }

    @Test
    void rechazaUnaFechaPasadaConConflicto() throws Exception {
        mvc.perform(post("/api/v1/meetups").header("Authorization", ana.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo(LocalDateTime.now().minusDays(1), 5)))
                .andExpect(status().isConflict());
    }

    @Test
    void rechazaUnCupoMenorADos() throws Exception {
        mvc.perform(post("/api/v1/meetups").header("Authorization", ana.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo(LocalDateTime.now().plusDays(2), 1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listaLosMeetupsProgramadosYLosPropios() throws Exception {
        crear(ana);

        mvc.perform(get("/api/v1/meetups").header("Authorization", luis.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].esOrganizador").value(false));
        mvc.perform(get("/api/v1/meetups/mios").header("Authorization", ana.autorizacion()))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/v1/meetups/mios").header("Authorization", luis.autorizacion()))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void consultarUnMeetupInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/api/v1/meetups/99999").header("Authorization", ana.autorizacion()))
                .andExpect(status().isNotFound());
    }

    @Test
    void soloElOrganizadorActualizaSuMeetup() throws Exception {
        long id = crear(ana);

        mvc.perform(put("/api/v1/meetups/" + id).header("Authorization", luis.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo(LocalDateTime.now().plusDays(3), 8)))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/meetups/" + id).header("Authorization", ana.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo(LocalDateTime.now().plusDays(3), 8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cupoMaximo").value(8));
    }

    @Test
    void soloElOrganizadorCancelaYDejaDeAparecerEnElListado() throws Exception {
        long id = crear(ana);

        mvc.perform(post("/api/v1/meetups/" + id + "/cancelar").header("Authorization", luis.autorizacion()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/meetups/" + id + "/cancelar").header("Authorization", ana.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));
        mvc.perform(get("/api/v1/meetups").header("Authorization", luis.autorizacion()))
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(post("/api/v1/meetups/" + id + "/cancelar").header("Authorization", ana.autorizacion()))
                .andExpect(status().isConflict());
    }
}
