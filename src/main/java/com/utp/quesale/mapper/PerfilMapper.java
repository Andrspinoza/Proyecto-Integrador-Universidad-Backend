package com.utp.quesale.mapper;

import com.google.common.collect.ImmutableList;
import com.utp.quesale.dto.ItemCatalogo;
import com.utp.quesale.dto.PerfilRespuesta;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Habilidad;
import com.utp.quesale.model.Interes;
import com.utp.quesale.model.Perfil;
import com.utp.quesale.model.Visibilidad;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Convierte perfiles del modelo en respuestas de la API.
 */
public final class PerfilMapper {

    private PerfilMapper() {
    }

    /**
     * Convierte un perfil mostrando todos sus datos.
     *
     * @param perfil perfil del modelo
     * @return respuesta completa
     */
    public static PerfilRespuesta completo(Perfil perfil) {
        Estudiante e = perfil.getEstudiante();
        return new PerfilRespuesta(e.getId(), e.getNombres(), e.getApellidos(), e.getUniversidad().getNombre(),
                perfil.getCarrera(), perfil.getCiclo(), perfil.getDescripcion(), perfil.getVisibilidad(),
                ordenados(perfil.getIntereses(), Interes::getId, Interes::getNombre),
                ordenados(perfil.getHabilidades(), Habilidad::getId, Habilidad::getNombre), false);
    }

    /**
     * Convierte un perfil mostrando solo el nombre y la universidad.
     *
     * @param perfil perfil del modelo
     * @return respuesta reducida
     */
    public static PerfilRespuesta reducido(Perfil perfil) {
        Estudiante e = perfil.getEstudiante();
        return new PerfilRespuesta(e.getId(), e.getNombres(), e.getApellidos(), e.getUniversidad().getNombre(),
                null, null, null, Visibilidad.PRIVADO, List.of(), List.of(), true);
    }

    /**
     * Ordena por nombre y convierte elementos de catálogo.
     *
     * @param elementos intereses o habilidades
     * @param id función que obtiene el identificador
     * @param nombre función que obtiene el nombre
     * @param <T> tipo del elemento
     * @return lista inmutable ordenada por nombre
     */
    public static <T> List<ItemCatalogo> ordenados(Collection<T> elementos, Function<T, Long> id,
                                                   Function<T, String> nombre) {
        return elementos.stream()
                .map(x -> new ItemCatalogo(id.apply(x), nombre.apply(x)))
                .sorted(Comparator.comparing(ItemCatalogo::nombre))
                .collect(ImmutableList.toImmutableList());
    }
}
