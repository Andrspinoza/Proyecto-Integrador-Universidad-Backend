package com.utp.quesale.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class EstudianteControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UniversidadDao universidades;

    private SesionPrueba ana;
    private SesionPrueba luis;
    private SesionPrueba rosa;

    @BeforeEach
    void datos() throws Exception {
        Universidad utp = new Universidad();
        utp.setNombre("Universidad Tecnologica del Peru");
        utp.setDominioCorreo("utp.edu.pe");
        utp = universidades.guardar(utp);
        ana = SesionPrueba.registrar(mvc, utp.getId(), "ana@utp.edu.pe");
        luis = SesionPrueba.registrar(mvc, utp.getId(), "luis@utp.edu.pe");
        rosa = SesionPrueba.registrar(mvc, utp.getId(), "rosa@utp.edu.pe");
        perfil(luis, "Ingenieria de Sistemas", 7, "PUBLICO");
        perfil(rosa, "Derecho", 3, "PRIVADO");
        perfil(ana, "Ingenieria de Sistemas", 7, "PUBLICO");
    }

    private void perfil(SesionPrueba sesion, String carrera, int ciclo, String visibilidad) throws Exception {
        String cuerpo = """
                {"carrera":"%s","ciclo":%d,"descripcion":"x","visibilidad":"%s","interesIds":[],"habilidadIds":[]}
                """.formatted(carrera, ciclo, visibilidad);
        mvc.perform(put("/api/v1/perfil/yo").header("Authorization", sesion.autorizacion())
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isOk());
    }

    @Test
    void laBusquedaRequiereToken() throws Exception {
        mvc.perform(get("/api/v1/estudiantes")).andExpect(status().isUnauthorized());
    }

    @Test
    void listaSoloPerfilesPublicosDeOtrosEstudiantes() throws Exception {
        mvc.perform(get("/api/v1/estudiantes").header("Authorization", ana.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].estudianteId").value(luis.id()));
    }

    @Test
    void filtraPorCarreraYCiclo() throws Exception {
        mvc.perform(get("/api/v1/estudiantes").param("carrera", "sistemas").param("ciclo", "7")
                        .header("Authorization", rosa.autorizacion()))
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/v1/estudiantes").param("ciclo", "1").header("Authorization", rosa.autorizacion()))
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
