package com.utp.quesale.service.impl;

import com.utp.quesale.dao.CuentaDao;
import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.dto.AuthRespuesta;
import com.utp.quesale.dto.LoginRequest;
import com.utp.quesale.dto.RegistroRequest;
import com.utp.quesale.dto.UsuarioRespuesta;
import com.utp.quesale.exception.CredencialesInvalidasException;
import com.utp.quesale.exception.RecursoNoEncontradoException;
import com.utp.quesale.exception.ReglaNegocioException;
import com.utp.quesale.model.Cuenta;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Rol;
import com.utp.quesale.model.Universidad;
import com.utp.quesale.security.TokenEmitido;
import com.utp.quesale.security.TokenServicio;
import com.utp.quesale.service.AuthService;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link AuthService}: contraseñas con hash BCrypt, correo institucional validado
 * contra el dominio de la universidad y respuesta idéntica ante cualquier credencial inválida.
 */
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private static final Logger AUDITORIA = LoggerFactory.getLogger("auditoria");

    private final CuentaDao cuentas;
    private final EstudianteDao estudiantes;
    private final UniversidadDao universidades;
    private final PasswordEncoder codificador;
    private final TokenServicio tokens;
    private final String hashFalso;

    /**
     * Crea el servicio con sus colaboradores.
     *
     * @param cuentas acceso a cuentas
     * @param estudiantes acceso a estudiantes
     * @param universidades acceso a universidades
     * @param codificador codificador de contraseñas
     * @param tokens emisor de tokens de acceso
     */
    public AuthServiceImpl(CuentaDao cuentas, EstudianteDao estudiantes, UniversidadDao universidades,
                           PasswordEncoder codificador, TokenServicio tokens) {
        this.cuentas = cuentas;
        this.estudiantes = estudiantes;
        this.universidades = universidades;
        this.codificador = codificador;
        this.tokens = tokens;
        this.hashFalso = codificador.encode("no-existe-" + UUID.randomUUID());
    }

    @Override
    public AuthRespuesta registrar(RegistroRequest solicitud) {
        String correo = normalizar(solicitud.correo());
        Universidad universidad = universidades.buscarPorId(solicitud.universidadId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Universidad no encontrada"));
        String dominio = StringUtils.substringAfterLast(correo, "@");
        String esperado = StringUtils.lowerCase(universidad.getDominioCorreo());
        if (!dominio.equals(esperado) && !dominio.endsWith("." + esperado)) {
            throw new ReglaNegocioException("El correo no pertenece al dominio de la universidad: @"
                    + universidad.getDominioCorreo());
        }
        if (cuentas.existePorCorreo(correo)) {
            throw new ReglaNegocioException("El correo ya esta registrado");
        }
        Cuenta cuenta = new Cuenta();
        cuenta.setCorreo(correo);
        cuenta.setPasswordHash(codificador.encode(solicitud.password()));
        cuenta.setRol(Rol.ESTUDIANTE);
        cuenta.setActiva(true);
        cuenta.setCreadaEn(Instant.now());
        cuenta = cuentas.guardar(cuenta);

        Estudiante estudiante = new Estudiante();
        estudiante.setCuenta(cuenta);
        estudiante.setUniversidad(universidad);
        estudiante.setNombres(StringUtils.normalizeSpace(solicitud.nombres()));
        estudiante.setApellidos(StringUtils.normalizeSpace(solicitud.apellidos()));
        estudiante = estudiantes.guardar(estudiante);

        AUDITORIA.info("registro exitoso cuentaId={} estudianteId={}", cuenta.getId(), estudiante.getId());
        return respuesta(cuenta, estudiante);
    }

    @Override
    public AuthRespuesta iniciarSesion(LoginRequest solicitud) {
        String correo = normalizar(solicitud.correo());
        Optional<Cuenta> encontrada = cuentas.buscarPorCorreo(correo);
        String hash = encontrada.map(Cuenta::getPasswordHash).orElse(hashFalso);
        boolean coincide = codificador.matches(solicitud.password(), hash);
        if (encontrada.isEmpty() || !coincide || !encontrada.get().isActiva()) {
            AUDITORIA.warn("inicio de sesion fallido correo={}", enmascarar(correo));
            throw new CredencialesInvalidasException();
        }
        Cuenta cuenta = encontrada.get();
        Estudiante estudiante = estudiantes.buscarPorCuentaId(cuenta.getId())
                .orElseThrow(CredencialesInvalidasException::new);
        AUDITORIA.info("inicio de sesion exitoso cuentaId={}", cuenta.getId());
        return respuesta(cuenta, estudiante);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioRespuesta usuarioActual(Long cuentaId) {
        Cuenta cuenta = cuentas.buscarPorId(cuentaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuenta no encontrada"));
        Estudiante estudiante = estudiantes.buscarPorCuentaId(cuentaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estudiante no encontrado"));
        return usuario(cuenta, estudiante);
    }

    private AuthRespuesta respuesta(Cuenta cuenta, Estudiante estudiante) {
        TokenEmitido token = tokens.emitir(cuenta, estudiante.getId());
        return new AuthRespuesta(token.valor(), "Bearer", token.expiraEnSegundos(), usuario(cuenta, estudiante));
    }

    private UsuarioRespuesta usuario(Cuenta cuenta, Estudiante estudiante) {
        Universidad universidad = estudiante.getUniversidad();
        return new UsuarioRespuesta(estudiante.getId(), cuenta.getCorreo(), estudiante.getNombres(),
                estudiante.getApellidos(), universidad.getId(), universidad.getNombre(), cuenta.getRol());
    }

    private static String normalizar(String correo) {
        return StringUtils.lowerCase(StringUtils.trim(correo));
    }

    private static String enmascarar(String correo) {
        int arroba = StringUtils.indexOf(correo, '@');
        return arroba < 0 ? "***" : StringUtils.left(correo, 2) + "***" + correo.substring(arroba);
    }
}
