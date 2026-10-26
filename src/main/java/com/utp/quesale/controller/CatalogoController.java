package com.utp.quesale.controller;

import com.utp.quesale.dto.ItemCatalogo;
import com.utp.quesale.service.PerfilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Catálogos de intereses y habilidades para armar el perfil.
 */
@RestController
@RequestMapping("/api/v1/catalogos")
@Tag(name = "Catalogos")
public class CatalogoController {

    private final PerfilService perfiles;

    /**
     * Crea el controlador con el servicio de perfil.
     *
     * @param perfiles servicio de perfil
     */
    public CatalogoController(PerfilService perfiles) {
        this.perfiles = perfiles;
    }

    /**
     * Lista los intereses disponibles.
     *
     * @return intereses ordenados por nombre
     */
    @GetMapping("/intereses")
    @Operation(summary = "Listar intereses")
    public List<ItemCatalogo> intereses() {
        return perfiles.intereses();
    }

    /**
     * Lista las habilidades disponibles.
     *
     * @return habilidades ordenadas por nombre
     */
    @GetMapping("/habilidades")
    @Operation(summary = "Listar habilidades")
    public List<ItemCatalogo> habilidades() {
        return perfiles.habilidades();
    }
}
