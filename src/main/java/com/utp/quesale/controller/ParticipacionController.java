package com.utp.quesale.controller;

import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.dto.ParticipacionRespuesta;
import com.utp.quesale.dto.ParticipanteRespuesta;
import com.utp.quesale.service.ParticipacionService;
import com.utp.quesale.util.Identidad;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints para solicitar participar, resolver solicitudes y retirarse de un meetup.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Participacion")
public class ParticipacionController {

    private final ParticipacionService participaciones;

    /**
     * Crea el controlador con el servicio de participación.
     *
     * @param participaciones servicio de participación
     */
    public ParticipacionController(ParticipacionService participaciones) {
        this.participaciones = participaciones;
    }

    /**
     * Solicita participar en un meetup.
     *
     * @param jwt token del usuario
     * @param meetupId meetup elegido
     * @return participación solicitada
     */
    @PostMapping("/meetups/{meetupId}/participaciones")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Solicitar participar en un meetup")
    public ParticipacionRespuesta solicitar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long meetupId) {
        return participaciones.solicitar(Identidad.estudianteId(jwt), meetupId);
    }

    /**
     * Retira la participación propia en un meetup.
     *
     * @param jwt token del usuario
     * @param meetupId meetup del que se retira
     * @return participación retirada
     */
    @DeleteMapping("/meetups/{meetupId}/participaciones/yo")
    @Operation(summary = "Retirarme de un meetup")
    public ParticipacionRespuesta retirar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long meetupId) {
        return participaciones.retirar(Identidad.estudianteId(jwt), meetupId);
    }

    /**
     * Lista los participantes de un meetup; solo el organizador puede verlos.
     *
     * @param jwt token del usuario
     * @param meetupId meetup consultado
     * @return participantes del meetup
     */
    @GetMapping("/meetups/{meetupId}/participantes")
    @Operation(summary = "Listar los participantes de mi meetup")
    public List<ParticipanteRespuesta> participantes(@AuthenticationPrincipal Jwt jwt, @PathVariable Long meetupId) {
        return participaciones.participantes(Identidad.estudianteId(jwt), meetupId);
    }

    /**
     * Aprueba una solicitud; solo el organizador puede hacerlo.
     *
     * @param jwt token del usuario
     * @param id solicitud a aprobar
     * @return participación confirmada
     */
    @PostMapping("/participaciones/{id}/aprobar")
    @Operation(summary = "Aprobar una solicitud de participacion")
    public ParticipacionRespuesta aprobar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return participaciones.decidir(Identidad.estudianteId(jwt), id, true);
    }

    /**
     * Rechaza una solicitud; solo el organizador puede hacerlo.
     *
     * @param jwt token del usuario
     * @param id solicitud a rechazar
     * @return participación rechazada
     */
    @PostMapping("/participaciones/{id}/rechazar")
    @Operation(summary = "Rechazar una solicitud de participacion")
    public ParticipacionRespuesta rechazar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return participaciones.decidir(Identidad.estudianteId(jwt), id, false);
    }

    /**
     * Lista los meetups en los que el usuario participa o ha solicitado participar.
     *
     * @param jwt token del usuario
     * @return meetups con participación activa
     */
    @GetMapping("/participaciones/mias")
    @Operation(summary = "Listar mis participaciones")
    public List<MeetupRespuesta> mias(@AuthenticationPrincipal Jwt jwt) {
        return participaciones.misParticipaciones(Identidad.estudianteId(jwt));
    }
}
