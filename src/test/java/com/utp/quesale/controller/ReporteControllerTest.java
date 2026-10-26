package com.utp.quesale.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.model.Universidad;
import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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
class ReporteControllerTest {

    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UniversidadDao universidades;

    private SesionPrueba ana;
    private SesionPrueba luis;
    private long meetupId;

    @BeforeEach
    void datos() throws Exception {
        Universidad utp = new Universidad();
        utp.setNombre("Universidad Tecnologica del Peru");
        utp.setDominioCorreo("utp.edu.pe");
        utp = universidades.guardar(utp);
        ana = SesionPrueba.registrar(mvc, utp.getId(), "ana@utp.edu.pe");
        luis = SesionPrueba.registrar(mvc, utp.getId(), "luis@utp.edu.pe");
        String cuerpo = """
                {"titulo":"Estudio","descripcion":"x","tipo":"ACADEMICO","fechaHora":"%s","lugar":"Biblioteca",
                 "cupoMaximo":5}
                """.formatted(LocalDateTime.now().plusDays(2).withNano(0));
        String json = mvc.perform(post("/api/v1/meetups").header("Authorization", ana.autorizacion())
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andReturn().getResponse()
                .getContentAsString();
        meetupId = ((Number) JsonPath.read(json, "$.id")).longValue();
        mvc.perform(post("/api/v1/meetups/" + meetupId + "/participaciones")
                .header("Authorization", luis.autorizacion())).andExpect(status().isCreated());
    }

    @Test
    void exportarRequiereToken() throws Exception {
        mvc.perform(get("/api/v1/meetups/" + meetupId + "/participantes/exportar"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elOrganizadorDescargaUnXlsxConLosParticipantes() throws Exception {
        byte[] contenido = mvc.perform(get("/api/v1/meetups/" + meetupId + "/participantes/exportar")
                        .header("Authorization", ana.autorizacion()))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", XLSX))
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=\"participantes-meetup-" + meetupId + ".xlsx\""))
                .andReturn().getResponse().getContentAsByteArray();

        XSSFWorkbook libro = new XSSFWorkbook(new ByteArrayInputStream(contenido));
        assertThat(libro.getSheetAt(0).getLastRowNum()).isEqualTo(1);
        assertThat(libro.getSheetAt(0).getRow(1).getCell(3).getStringCellValue()).isEqualTo("SOLICITADA");
    }

    @Test
    void unNoOrganizadorNoPuedeExportar() throws Exception {
        mvc.perform(get("/api/v1/meetups/" + meetupId + "/participantes/exportar")
                .header("Authorization", luis.autorizacion())).andExpect(status().isForbidden());
    }
}
