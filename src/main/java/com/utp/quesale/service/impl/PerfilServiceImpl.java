package com.utp.quesale.service.impl;

import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.HabilidadDao;
import com.utp.quesale.dao.InteresDao;
import com.utp.quesale.dao.PerfilDao;
import com.utp.quesale.dto.ItemCatalogo;
import com.utp.quesale.dto.PerfilRequest;
import com.utp.quesale.dto.PerfilRespuesta;
import com.utp.quesale.exception.RecursoNoEncontradoException;
import com.utp.quesale.exception.ReglaNegocioException;
import com.utp.quesale.mapper.PerfilMapper;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Habilidad;
import com.utp.quesale.model.Interes;
import com.utp.quesale.model.Perfil;
import com.utp.quesale.model.Visibilidad;
import com.utp.quesale.service.PerfilService;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link PerfilService}: el perfil privado solo muestra nombre y universidad a terceros.
 */
@Service
@Transactional
public class PerfilServiceImpl implements PerfilService {

    private final PerfilDao perfiles;
    private final EstudianteDao estudiantes;
    private final InteresDao intereses;
    private final HabilidadDao habilidades;

    /**
     * Crea el servicio con sus colaboradores.
     *
     * @param perfiles acceso a perfiles
     * @param estudiantes acceso a estudiantes
     * @param intereses acceso al catálogo de intereses
     * @param habilidades acceso al catálogo de habilidades
     */
    public PerfilServiceImpl(PerfilDao perfiles, EstudianteDao estudiantes, InteresDao intereses,
                             HabilidadDao habilidades) {
        this.perfiles = perfiles;
        this.estudiantes = estudiantes;
        this.intereses = intereses;
        this.habilidades = habilidades;
    }

    @Override
    public PerfilRespuesta obtenerPropio(Long estudianteId) {
        return PerfilMapper.completo(perfilDe(estudianteId));
    }

    @Override
    public PerfilRespuesta actualizar(Long estudianteId, PerfilRequest solicitud) {
        Perfil perfil = perfilDe(estudianteId);
        perfil.setCarrera(StringUtils.trimToNull(solicitud.carrera()));
        perfil.setCiclo(solicitud.ciclo());
        perfil.setDescripcion(StringUtils.trimToNull(solicitud.descripcion()));
        perfil.setVisibilidad(solicitud.visibilidad());
        perfil.setIntereses(new HashSet<>(elegidos(solicitud.interesIds(), intereses::buscarPorIds, "interes")));
        perfil.setHabilidades(new HashSet<>(elegidos(solicitud.habilidadIds(), habilidades::buscarPorIds,
                "habilidad")));
        return PerfilMapper.completo(perfiles.guardar(perfil));
    }

    @Override
    @Transactional(readOnly = true)
    public PerfilRespuesta verDe(Long solicitanteId, Long estudianteId) {
        Perfil perfil = perfilDe(estudianteId);
        boolean propio = solicitanteId.equals(estudianteId);
        if (perfil.getVisibilidad() == Visibilidad.PRIVADO && !propio) {
            return PerfilMapper.reducido(perfil);
        }
        return PerfilMapper.completo(perfil);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItemCatalogo> intereses() {
        return PerfilMapper.ordenados(intereses.listar(), Interes::getId, Interes::getNombre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItemCatalogo> habilidades() {
        return PerfilMapper.ordenados(habilidades.listar(), Habilidad::getId, Habilidad::getNombre);
    }

    private Perfil perfilDe(Long estudianteId) {
        Estudiante estudiante = estudiantes.buscarPorId(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estudiante no encontrado"));
        return perfiles.buscarPorEstudianteId(estudianteId).orElseGet(() -> {
            Perfil nuevo = new Perfil();
            nuevo.setEstudiante(estudiante);
            nuevo.setVisibilidad(Visibilidad.PUBLICO);
            return perfiles.guardar(nuevo);
        });
    }

    private <T> Collection<T> elegidos(Set<Long> ids, Function<Set<Long>, List<T>> buscar, String tipo) {
        if (CollectionUtils.isEmpty(ids)) {
            return List.of();
        }
        List<T> encontrados = buscar.apply(ids);
        if (encontrados.size() != ids.size()) {
            throw new ReglaNegocioException("Alguno de los " + tipo + "s elegidos no existe");
        }
        return encontrados;
    }
}
