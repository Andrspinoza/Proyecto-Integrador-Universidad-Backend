package com.utp.quesale.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.utp.quesale.dao.CuentaDao;
import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.dto.AuthRespuesta;
import com.utp.quesale.dto.LoginRequest;
import com.utp.quesale.dto.RegistroRequest;
import com.utp.quesale.exception.CredencialesInvalidasException;
import com.utp.quesale.exception.RecursoNoEncontradoException;
import com.utp.quesale.exception.ReglaNegocioException;
import com.utp.quesale.model.Cuenta;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Rol;
import com.utp.quesale.model.Universidad;
import com.utp.quesale.security.TokenEmitido;
import com.utp.quesale.security.TokenServicio;
import com.utp.quesale.service.impl.AuthServiceImpl;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthServiceTest {

    @Mock
    private CuentaDao cuentas;
    @Mock
    private EstudianteDao estudiantes;
    @Mock
    private UniversidadDao universidades;
    @Mock
    private TokenServicio tokens;

    private PasswordEncoder codificador;
    private AuthService servicio;
    private Universidad utp;

    @BeforeEach
    void preparar() {
        codificador = spy(new BCryptPasswordEncoder(4));
        servicio = new AuthServiceImpl(cuentas, estudiantes, universidades, codificador, tokens);
        utp = new Universidad();
        utp.setId(1L);
        utp.setNombre("Universidad Tecnologica del Peru");
        utp.setDominioCorreo("utp.edu.pe");
        when(universidades.buscarPorId(1L)).thenReturn(Optional.of(utp));
        when(cuentas.existePorCorreo(any())).thenReturn(false);
        when(cuentas.guardar(any())).thenAnswer(inv -> {
            Cuenta c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });
        when(estudiantes.guardar(any())).thenAnswer(inv -> {
            Estudiante e = inv.getArgument(0);
            e.setId(20L);
            return e;
        });
        when(tokens.emitir(any(), any())).thenReturn(new TokenEmitido("token-de-prueba", 7200));
    }

    private RegistroRequest registro(String correo, String password) {
        return new RegistroRequest(correo, password, "Ana", "Quispe", 1L);
    }

    private Cuenta cuentaExistente(String password, boolean activa) {
        Cuenta c = new Cuenta();
        c.setId(10L);
        c.setCorreo("ana@utp.edu.pe");
        c.setPasswordHash(codificador.encode(password));
        c.setRol(Rol.ESTUDIANTE);
        c.setActiva(activa);
        c.setCreadaEn(Instant.now());
        Estudiante e = new Estudiante();
        e.setId(20L);
        e.setCuenta(c);
        e.setUniversidad(utp);
        e.setNombres("Ana");
        e.setApellidos("Quispe");
        when(cuentas.buscarPorCorreo("ana@utp.edu.pe")).thenReturn(Optional.of(c));
        when(cuentas.buscarPorId(10L)).thenReturn(Optional.of(c));
        when(estudiantes.buscarPorCuentaId(10L)).thenReturn(Optional.of(e));
        return c;
    }

    @Test
    void registraUnaCuentaDeEstudianteActivaConLaContrasenaProtegidaConBcrypt() {
        servicio.registrar(registro("ana@utp.edu.pe", "Clave1234"));

        ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);
        verify(cuentas).guardar(captor.capture());
        Cuenta guardada = captor.getValue();
        assertThat(guardada.getRol()).isEqualTo(Rol.ESTUDIANTE);
        assertThat(guardada.isActiva()).isTrue();
        assertThat(guardada.getPasswordHash()).isNotEqualTo("Clave1234").startsWith("$2");
        assertThat(codificador.matches("Clave1234", guardada.getPasswordHash())).isTrue();
    }

    @Test
    void normalizaElCorreoAntesDeGuardarlo() {
        servicio.registrar(registro("  Ana@UTP.edu.pe ", "Clave1234"));

        ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);
        verify(cuentas).guardar(captor.capture());
        assertThat(captor.getValue().getCorreo()).isEqualTo("ana@utp.edu.pe");
    }

    @Test
    void devuelveElTokenYLosDatosDelUsuarioAlRegistrar() {
        AuthRespuesta respuesta = servicio.registrar(registro("ana@utp.edu.pe", "Clave1234"));

        assertThat(respuesta.token()).isEqualTo("token-de-prueba");
        assertThat(respuesta.tipo()).isEqualTo("Bearer");
        assertThat(respuesta.usuario().estudianteId()).isEqualTo(20L);
        assertThat(respuesta.usuario().universidad()).isEqualTo("Universidad Tecnologica del Peru");
    }

    @Test
    void rechazaUnCorreoQueNoPerteneceAlDominioDeLaUniversidad() {
        assertThatThrownBy(() -> servicio.registrar(registro("ana@gmail.com", "Clave1234")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("dominio");

        verify(cuentas, never()).guardar(any());
    }

    @Test
    void rechazaUnCorreoYaRegistrado() {
        when(cuentas.existePorCorreo("ana@utp.edu.pe")).thenReturn(true);

        assertThatThrownBy(() -> servicio.registrar(registro("ana@utp.edu.pe", "Clave1234")))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void rechazaUnaUniversidadInexistente() {
        when(universidades.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.registrar(new RegistroRequest("ana@utp.edu.pe", "Clave1234", "Ana", "Quispe", 99L)))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void inicioDeSesionCorrectoDevuelveElToken() {
        cuentaExistente("Clave1234", true);

        AuthRespuesta respuesta = servicio.iniciarSesion(new LoginRequest("ana@utp.edu.pe", "Clave1234"));

        assertThat(respuesta.token()).isEqualTo("token-de-prueba");
        assertThat(respuesta.usuario().correo()).isEqualTo("ana@utp.edu.pe");
    }

    @Test
    void contrasenaIncorrectaSeRechazaConCredencialesInvalidas() {
        cuentaExistente("Clave1234", true);

        assertThatThrownBy(() -> servicio.iniciarSesion(new LoginRequest("ana@utp.edu.pe", "Otra12345")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void unaCuentaInactivaNoPuedeIniciarSesion() {
        cuentaExistente("Clave1234", false);

        assertThatThrownBy(() -> servicio.iniciarSesion(new LoginRequest("ana@utp.edu.pe", "Clave1234")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void unCorreoInexistenteDaLaMismaRespuestaYTambienComparaContrasenas() {
        when(cuentas.buscarPorCorreo("nadie@utp.edu.pe")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.iniciarSesion(new LoginRequest("nadie@utp.edu.pe", "Clave1234")))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("Credenciales invalidas");

        verify(codificador).matches(any(), any());
    }

    @Test
    void devuelveLosDatosDelUsuarioAutenticado() {
        cuentaExistente("Clave1234", true);

        assertThat(servicio.usuarioActual(10L).nombres()).isEqualTo("Ana");
    }

    @Test
    void siLaCuentaNoTieneEstudianteNoEncuentraAlUsuario() {
        cuentaExistente("Clave1234", true);
        when(estudiantes.buscarPorCuentaId(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.usuarioActual(10L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
