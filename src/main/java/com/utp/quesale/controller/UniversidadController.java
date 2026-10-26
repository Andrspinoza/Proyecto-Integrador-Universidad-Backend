package com.utp.quesale.controller;

import com.utp.quesale.dto.UniversidadRespuesta;
import com.utp.quesale.service.UniversidadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint público con las universidades disponibles para el registro.
 */
@RestController
@RequestMapping("/api/v1/universidades")
@Tag(name = "Universidades")
public class UniversidadController {

    private final UniversidadService universidades;

    /**
     * Crea el controlador con el servicio de universidades.
     *
     * @param universidades servicio de universidades
     */
    public UniversidadController(UniversidadService universidades) {
        this.universidades = universidades;
    }

    /**
     * Lista las universidades registradas.
     *
     * @return universidades ordenadas por nombre
     */
    @GetMapping
    @Operation(summary = "Listar universidades")
    public List<UniversidadRespuesta> listar() {
        return universidades.listar();
    }
}
