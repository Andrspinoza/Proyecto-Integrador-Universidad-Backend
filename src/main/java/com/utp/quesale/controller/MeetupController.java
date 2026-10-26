package com.utp.quesale.controller;

import com.utp.quesale.dto.MeetupRequest;
import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.model.TipoMeetup;
import com.utp.quesale.service.MeetupService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints para crear, consultar, modificar y cancelar meetups.
 */
@RestController
@RequestMapping("/api/v1/meetups")
@Tag(name = "Meetups")
public class MeetupController {

    private final MeetupService meetups;

    /**
     * Crea el controlador con el servicio de meetups.
     *
     * @param meetups servicio de meetups
     */
    public MeetupController(MeetupService meetups) {
        this.meetups = meetups;
    }

    /**
     * Crea un meetup cuyo organizador es el usuario autenticado.
     *
     * @param jwt token del usuario
     * @param solicitud datos del meetup
     * @return meetup creado
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un meetup")
    public MeetupRespuesta crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MeetupRequest solicitud) {
        return meetups.crear(Identidad.estudianteId(jwt), solicitud);
    }

    /**
     * Lista los meetups programados aplicando los filtros recibidos.
     *
     * @param jwt token del usuario
     * @param tipo tipo de meetup
     * @param universidadId universidad del meetup
     * @param texto texto contenido en el título o la descripción
     * @return meetups ordenados por fecha
     */
    @GetMapping
    @Operation(summary = "Listar meetups programados")
    public List<MeetupRespuesta> listar(@AuthenticationPrincipal Jwt jwt,
                                        @RequestParam(required = false) TipoMeetup tipo,
                                        @RequestParam(required = false) Long universidadId,
                                        @RequestParam(required = false) String texto) {
        return meetups.listar(Identidad.estudianteId(jwt), tipo, universidadId, texto);
    }

    /**
     * Lista los meetups organizados por el usuario autenticado.
     *
     * @param jwt token del usuario
     * @return meetups propios
     */
    @GetMapping("/mios")
    @Operation(summary = "Listar los meetups que organizo")
    public List<MeetupRespuesta> mios(@AuthenticationPrincipal Jwt jwt) {
        return meetups.organizados(Identidad.estudianteId(jwt));
    }

    /**
     * Obtiene un meetup.
     *
     * @param jwt token del usuario
     * @param id meetup buscado
     * @return meetup encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener un meetup")
    public MeetupRespuesta obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return meetups.obtener(Identidad.estudianteId(jwt), id);
    }

    /**
     * Modifica un meetup; solo el organizador puede hacerlo.
     *
     * @param jwt token del usuario
     * @param id meetup a modificar
     * @param solicitud nuevos datos
     * @return meetup actualizado
     */
    @PutMapping("/{id}")
    @Operation(summary = "Modificar un meetup")
    public MeetupRespuesta actualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                      @Valid @RequestBody MeetupRequest solicitud) {
        return meetups.actualizar(Identidad.estudianteId(jwt), id, solicitud);
    }

    /**
     * Cancela un meetup; solo el organizador puede hacerlo.
     *
     * @param jwt token del usuario
     * @param id meetup a cancelar
     * @return meetup cancelado
     */
    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar un meetup")
    public MeetupRespuesta cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return meetups.cancelar(Identidad.estudianteId(jwt), id);
    }
}
