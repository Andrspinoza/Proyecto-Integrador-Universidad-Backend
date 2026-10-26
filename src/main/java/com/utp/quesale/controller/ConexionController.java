package com.utp.quesale.controller;

import com.utp.quesale.dto.ConexionRequest;
import com.utp.quesale.dto.ConexionRespuesta;
import com.utp.quesale.service.ConexionService;
import com.utp.quesale.util.Identidad;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de solicitudes de conexión y lista de contactos.
 */
@RestController
@RequestMapping("/api/v1/conexiones")
@Tag(name = "Conexiones")
public class ConexionController {

    private final ConexionService conexiones;

    /**
     * Crea el controlador con el servicio de conexiones.
     *
     * @param conexiones servicio de conexiones
     */
    public ConexionController(ConexionService conexiones) {
        this.conexiones = conexiones;
    }

    /**
     * Envía una solicitud de conexión.
     *
     * @param jwt token del usuario
     * @param solicitud destinatario de la solicitud
     * @return conexión pendiente
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enviar una solicitud de conexion")
    public ConexionRespuesta solicitar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ConexionRequest solicitud) {
        return conexiones.solicitar(Identidad.estudianteId(jwt), solicitud.destinatarioId());
    }

    /**
     * Acepta una solicitud recibida.
     *
     * @param jwt token del usuario
     * @param id solicitud a aceptar
     * @return conexión aceptada
     */
    @PostMapping("/{id}/aceptar")
    @Operation(summary = "Aceptar una solicitud")
    public ConexionRespuesta aceptar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return conexiones.responder(Identidad.estudianteId(jwt), id, true);
    }

    /**
     * Rechaza una solicitud recibida.
     *
     * @param jwt token del usuario
     * @param id solicitud a rechazar
     * @return conexión rechazada
     */
    @PostMapping("/{id}/rechazar")
    @Operation(summary = "Rechazar una solicitud")
    public ConexionRespuesta rechazar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return conexiones.responder(Identidad.estudianteId(jwt), id, false);
    }

    /**
     * Cancela una solicitud enviada.
     *
     * @param jwt token del usuario
     * @param id solicitud a cancelar
     * @return conexión cancelada
     */
    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar una solicitud enviada")
    public ConexionRespuesta cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return conexiones.cancelar(Identidad.estudianteId(jwt), id);
    }

    /**
     * Lista los contactos del usuario.
     *
     * @param jwt token del usuario
     * @return conexiones aceptadas
     */
    @GetMapping
    @Operation(summary = "Listar mis contactos")
    public List<ConexionRespuesta> contactos(@AuthenticationPrincipal Jwt jwt) {
        return conexiones.contactos(Identidad.estudianteId(jwt));
    }

    /**
     * Lista las solicitudes recibidas pendientes.
     *
     * @param jwt token del usuario
     * @return solicitudes recibidas
     */
    @GetMapping("/recibidas")
    @Operation(summary = "Listar solicitudes recibidas")
    public List<ConexionRespuesta> recibidas(@AuthenticationPrincipal Jwt jwt) {
        return conexiones.recibidas(Identidad.estudianteId(jwt));
    }

    /**
     * Lista las solicitudes enviadas pendientes.
     *
     * @param jwt token del usuario
     * @return solicitudes enviadas
     */
    @GetMapping("/enviadas")
    @Operation(summary = "Listar solicitudes enviadas")
    public List<ConexionRespuesta> enviadas(@AuthenticationPrincipal Jwt jwt) {
        return conexiones.enviadas(Identidad.estudianteId(jwt));
    }
}
