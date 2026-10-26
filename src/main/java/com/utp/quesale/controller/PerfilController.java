package com.utp.quesale.controller;

import com.utp.quesale.dto.PerfilRequest;
import com.utp.quesale.dto.PerfilRespuesta;
import com.utp.quesale.service.PerfilService;
import com.utp.quesale.util.Identidad;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints del perfil propio y de consulta del perfil de otros estudiantes.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Perfil")
public class PerfilController {

    private final PerfilService perfiles;

    /**
     * Crea el controlador con el servicio de perfil.
     *
     * @param perfiles servicio de perfil
     */
    public PerfilController(PerfilService perfiles) {
        this.perfiles = perfiles;
    }

    /**
     * Devuelve el perfil del usuario autenticado.
     *
     * @param jwt token del usuario
     * @return perfil completo
     */
    @GetMapping("/perfil/yo")
    @Operation(summary = "Obtener mi perfil")
    public PerfilRespuesta miPerfil(@AuthenticationPrincipal Jwt jwt) {
        return perfiles.obtenerPropio(Identidad.estudianteId(jwt));
    }

    /**
     * Actualiza el perfil del usuario autenticado.
     *
     * @param jwt token del usuario
     * @param solicitud nuevos datos del perfil
     * @return perfil actualizado
     */
    @PutMapping("/perfil/yo")
    @Operation(summary = "Actualizar mi perfil")
    public PerfilRespuesta actualizar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PerfilRequest solicitud) {
        return perfiles.actualizar(Identidad.estudianteId(jwt), solicitud);
    }

    /**
     * Consulta el perfil de otro estudiante respetando su visibilidad.
     *
     * @param jwt token del usuario
     * @param id estudiante consultado
     * @return perfil completo o vista reducida
     */
    @GetMapping("/estudiantes/{id}/perfil")
    @Operation(summary = "Ver el perfil de un estudiante")
    public PerfilRespuesta perfilDe(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return perfiles.verDe(Identidad.estudianteId(jwt), id);
    }
}
