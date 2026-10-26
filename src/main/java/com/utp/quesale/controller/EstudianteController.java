package com.utp.quesale.controller;

import com.utp.quesale.dto.PerfilRespuesta;
import com.utp.quesale.service.EstudianteService;
import com.utp.quesale.util.Identidad;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Búsqueda de estudiantes con filtros.
 */
@RestController
@RequestMapping("/api/v1/estudiantes")
@Tag(name = "Estudiantes")
public class EstudianteController {

    private final EstudianteService estudiantes;

    /**
     * Crea el controlador con el servicio de búsqueda.
     *
     * @param estudiantes servicio de búsqueda
     */
    public EstudianteController(EstudianteService estudiantes) {
        this.estudiantes = estudiantes;
    }

    /**
     * Busca estudiantes con perfil público aplicando los filtros recibidos.
     *
     * @param jwt token del usuario
     * @param universidadId universidad del estudiante
     * @param carrera texto contenido en la carrera
     * @param ciclo ciclo exacto
     * @param interesId interés que debe tener
     * @param habilidadId habilidad que debe tener
     * @return perfiles encontrados
     */
    @GetMapping
    @Operation(summary = "Buscar estudiantes")
    public List<PerfilRespuesta> buscar(@AuthenticationPrincipal Jwt jwt,
                                        @RequestParam(required = false) Long universidadId,
                                        @RequestParam(required = false) String carrera,
                                        @RequestParam(required = false) Integer ciclo,
                                        @RequestParam(required = false) Long interesId,
                                        @RequestParam(required = false) Long habilidadId) {
        return estudiantes.buscar(Identidad.estudianteId(jwt), universidadId, carrera, ciclo, interesId, habilidadId);
    }
}
