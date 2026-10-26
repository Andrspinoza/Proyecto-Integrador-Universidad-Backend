package com.utp.quesale.dto;

import com.utp.quesale.model.Visibilidad;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * Datos editables del perfil de un estudiante.
 *
 * @param carrera carrera que estudia
 * @param ciclo ciclo académico actual
 * @param descripcion presentación breve
 * @param visibilidad si el perfil es público o privado
 * @param interesIds intereses elegidos
 * @param habilidadIds habilidades elegidas
 */
public record PerfilRequest(
        @Size(max = 100) String carrera,
        @Min(1) @Max(12) Integer ciclo,
        @Size(max = 500) String descripcion,
        @NotNull Visibilidad visibilidad,
        @Size(max = 10) Set<Long> interesIds,
        @Size(max = 10) Set<Long> habilidadIds) {
}
