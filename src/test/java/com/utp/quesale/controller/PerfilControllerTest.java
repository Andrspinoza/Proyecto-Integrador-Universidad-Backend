package com.utp.quesale.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.utp.quesale.dao.InteresDao;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.model.Interes;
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
class PerfilControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UniversidadDao universidades;
    @Autowired
    private InteresDao intereses;

    private Interes musica;
    private SesionPrueba ana;
    private SesionPrueba luis;

    @BeforeEach
    void datos() throws Exception {
        Universidad utp = new Universidad();
        utp.setNombre("Universidad Tecnologica del Peru");
        utp.setDominioCorreo("utp.edu.pe");
        utp = universidades.guardar(utp);
        musica = new Interes();
        musica.setNombre("Musica");
        musica = intereses.guardar(musica);
        ana = SesionPrueba.registrar(mvc, utp.getId(), "ana@utp.edu.pe");
        luis = SesionPrueba.registrar(mvc, utp.getId(), "luis@utp.edu.pe");
    }

    private String cuerpo(String visibilidad, int ciclo, String interesIds) {
        return """
                {"carrera":"Ingenieria de Sistemas","ciclo":%d,"descripcion":"Hola","visibilidad":"%s",
                 "interesIds":[%s],"habilidadIds":[]}
                """.formatted(ciclo, visibilidad, interesIds);
    }

    @Test
    void elPerfilPropioRequiereToken() throws Exception {
        mvc.perform(get("/api/v1/perfil/yo")).andExpect(status().isUnauthorized());
    }

    @Test
    void creaElPerfilVacioLaPrimeraVez() throws Exception {
        mvc.perform(get("/api/v1/perfil/yo").header("Authorization", ana.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estudianteId").value(ana.id()))
                .andExpect(jsonPath("$.visibilidad").value("PUBLICO"));
    }

    @Test
    void actualizaElPerfilPropio() throws Exception {
        mvc.perform(put("/api/v1/perfil/yo").header("Authorization", ana.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo("PUBLICO", 7, "" + musica.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carrera").value("Ingenieria de Sistemas"))
                .andExpect(jsonPath("$.ciclo").value(7))
                .andExpect(jsonPath("$.intereses[0].nombre").value("Musica"));
    }

    @Test
    void rechazaUnCicloFueraDeRango() throws Exception {
        mvc.perform(put("/api/v1/perfil/yo").header("Authorization", ana.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo("PUBLICO", 20, "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazaUnInteresInexistente() throws Exception {
        mvc.perform(put("/api/v1/perfil/yo").header("Authorization", ana.autorizacion())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo("PUBLICO", 5, "9999")))
                .andExpect(status().isConflict());
    }

    @Test
    void otroEstudianteVeSoloLoBasicoDeUnPerfilPrivado() throws Exception {
        mvc.perform(put("/api/v1/perfil/yo").header("Authorization", ana.autorizacion())
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo("PRIVADO", 7, "")));

        mvc.perform(get("/api/v1/estudiantes/" + ana.id() + "/perfil").header("Authorization", luis.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restringido").value(true))
                .andExpect(jsonPath("$.carrera").doesNotExist())
                .andExpect(jsonPath("$.nombres").value("Prueba"));
    }

    @Test
    void otroEstudianteVeElPerfilPublicoCompleto() throws Exception {
        mvc.perform(put("/api/v1/perfil/yo").header("Authorization", ana.autorizacion())
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo("PUBLICO", 7, "")));

        mvc.perform(get("/api/v1/estudiantes/" + ana.id() + "/perfil").header("Authorization", luis.autorizacion()))
                .andExpect(jsonPath("$.restringido").value(false))
                .andExpect(jsonPath("$.carrera").value("Ingenieria de Sistemas"));
    }

    @Test
    void consultarUnEstudianteInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/api/v1/estudiantes/99999/perfil").header("Authorization", ana.autorizacion()))
                .andExpect(status().isNotFound());
    }

    @Test
    void losCatalogosRequierenTokenYListanLosInteresesGuardados() throws Exception {
        mvc.perform(get("/api/v1/catalogos/intereses")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/catalogos/intereses").header("Authorization", ana.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Musica"));
        mvc.perform(get("/api/v1/catalogos/habilidades").header("Authorization", ana.autorizacion()))
                .andExpect(status().isOk());
    }
}
