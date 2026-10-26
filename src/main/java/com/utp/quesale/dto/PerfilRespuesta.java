package com.utp.quesale.dto;

import com.utp.quesale.model.Visibilidad;
import java.util.List;

/**
 * Perfil de un estudiante tal como lo ve quien lo consulta.
 *
 * @param estudianteId identificador del estudiante
 * @param nombres nombres
 * @param apellidos apellidos
 * @param universidad nombre de la universidad
 * @param carrera carrera, vacía si el perfil es restringido
 * @param ciclo ciclo, nulo si el perfil es restringido
 * @param descripcion presentación, vacía si el perfil es restringido
 * @param visibilidad visibilidad configurada
 * @param intereses intereses, vacíos si el perfil es restringido
 * @param habilidades habilidades, vacías si el perfil es restringido
 * @param restringido verdadero cuando el perfil es privado y se muestra la vista reducida
 */
public record PerfilRespuesta(Long estudianteId, String nombres, String apellidos, String universidad,
                              String carrera, Integer ciclo, String descripcion, Visibilidad visibilidad,
                              List<ItemCatalogo> intereses, List<ItemCatalogo> habilidades, boolean restringido) {
}
