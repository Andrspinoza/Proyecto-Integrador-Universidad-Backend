package com.utp.quesale.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.utp.quesale.dao.CuentaDao;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.model.Universidad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UniversidadDao universidades;
    @Autowired
    private CuentaDao cuentas;

    private Universidad utp;

    @BeforeEach
    void datos() {
        utp = new Universidad();
        utp.setNombre("Universidad Tecnologica del Peru");
        utp.setDominioCorreo("utp.edu.pe");
        utp = universidades.guardar(utp);
    }

    private String registro(String correo, String password) {
        return """
                {"correo":"%s","password":"%s","nombres":"Ana","apellidos":"Quispe","universidadId":%d}
                """.formatted(correo, password, utp.getId());
    }

    private MvcResult registrar(String correo, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content(registro(correo, password))).andReturn();
    }

    private String token(String correo, String password) throws Exception {
        MvcResult resultado = registrar(correo, password);
        return JsonPath.read(resultado.getResponse().getContentAsString(), "$.token");
    }

    @Test
    void registraAUnEstudianteYDevuelveElToken() throws Exception {
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("ana@utp.edu.pe", "Clave1234")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.usuario.correo").value("ana@utp.edu.pe"))
                .andExpect(jsonPath("$.usuario.rol").value("ESTUDIANTE"));
    }

    @Test
    void laRespuestaNuncaExponeLaContrasenaNiSuHash() throws Exception {
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("ana@utp.edu.pe", "Clave1234")))
                .andExpect(content().string(not(containsString("Clave1234"))))
                .andExpect(content().string(not(containsString("$2"))))
                .andExpect(content().string(not(containsString("passwordHash"))));
    }

    @Test
    void guardaLaContrasenaComoHashBcryptYNoEnTextoPlano() throws Exception {
        registrar("ana@utp.edu.pe", "Clave1234");

        String hash = cuentas.buscarPorCorreo("ana@utp.edu.pe").orElseThrow().getPasswordHash();

        assertThat(hash).startsWith("$2").isNotEqualTo("Clave1234");
    }

    @Test
    void rechazaUnaContrasenaDebilConDetalleDelCampo() throws Exception {
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("ana@utp.edu.pe", "debil")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles[0]").value(containsString("password")));
    }

    @Test
    void rechazaUnCorreoDeOtroDominio() throws Exception {
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("ana@gmail.com", "Clave1234")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value(containsString("dominio")));
    }

    @Test
    void rechazaUnCorreoYaRegistrado() throws Exception {
        registrar("ana@utp.edu.pe", "Clave1234");

        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("ana@utp.edu.pe", "Clave1234")))
                .andExpect(status().isConflict());
    }

    @Test
    void iniciaSesionConCredencialesCorrectas() throws Exception {
        registrar("ana@utp.edu.pe", "Clave1234");

        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"ana@utp.edu.pe\",\"password\":\"Clave1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void rechazaUnaContrasenaIncorrectaConUnMensajeGenerico() throws Exception {
        registrar("ana@utp.edu.pe", "Clave1234");

        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"ana@utp.edu.pe\",\"password\":\"Otra12345\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Credenciales invalidas"));
    }

    @Test
    void unCorreoInexistenteRecibeLaMismaRespuestaQueUnaContrasenaIncorrecta() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"nadie@utp.edu.pe\",\"password\":\"Clave1234\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Credenciales invalidas"));
    }

    @Test
    void unaRutaProtegidaSinTokenDevuelve401() throws Exception {
        mvc.perform(get("/api/v1/auth/yo")).andExpect(status().isUnauthorized());
    }

    @Test
    void unaRutaProtegidaConTokenValidoDevuelveElUsuarioAutenticado() throws Exception {
        String token = token("ana@utp.edu.pe", "Clave1234");

        mvc.perform(get("/api/v1/auth/yo").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("ana@utp.edu.pe"))
                .andExpect(jsonPath("$.nombres").value("Ana"));
    }

    @Test
    void unTokenAlteradoSeRechaza() throws Exception {
        String token = token("ana@utp.edu.pe", "Clave1234");

        mvc.perform(get("/api/v1/auth/yo").header("Authorization", "Bearer " + token + "x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listaLasUniversidadesSinNecesitarToken() throws Exception {
        mvc.perform(get("/api/v1/universidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].dominioCorreo").value("utp.edu.pe"));
    }

    @Test
    void cadaRespuestaTraeElIdentificadorDePeticion() throws Exception {
        mvc.perform(get("/api/v1/universidades")).andExpect(header().exists("X-Request-Id"));
    }
}
