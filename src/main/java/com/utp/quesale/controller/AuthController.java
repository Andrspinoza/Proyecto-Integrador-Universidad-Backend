package com.utp.quesale.controller;

import com.utp.quesale.dto.AuthRespuesta;
import com.utp.quesale.dto.LoginRequest;
import com.utp.quesale.dto.RegistroRequest;
import com.utp.quesale.dto.UsuarioRespuesta;
import com.utp.quesale.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de registro, inicio de sesión y consulta del usuario autenticado.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticacion")
public class AuthController {

    private final AuthService auth;

    /**
     * Crea el controlador con el servicio de autenticación.
     *
     * @param auth servicio de autenticación
     */
    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    /**
     * Registra a un estudiante con su correo institucional.
     *
     * @param solicitud datos del registro
     * @return token y datos del usuario
     */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un estudiante")
    public AuthRespuesta registro(@Valid @RequestBody RegistroRequest solicitud) {
        return auth.registrar(solicitud);
    }

    /**
     * Inicia sesión con correo y contraseña.
     *
     * @param solicitud credenciales
     * @return token y datos del usuario
     */
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion")
    public AuthRespuesta login(@Valid @RequestBody LoginRequest solicitud) {
        return auth.iniciarSesion(solicitud);
    }

    /**
     * Devuelve los datos del usuario autenticado.
     *
     * @param jwt token del usuario
     * @return datos públicos del usuario
     */
    @GetMapping("/yo")
    @Operation(summary = "Obtener el usuario autenticado")
    public UsuarioRespuesta yo(@AuthenticationPrincipal Jwt jwt) {
        return auth.usuarioActual(Long.valueOf(jwt.getSubject()));
    }
}
