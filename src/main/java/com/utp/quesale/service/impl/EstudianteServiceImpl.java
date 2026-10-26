package com.utp.quesale.service.impl;

import com.utp.quesale.dao.PerfilDao;
import com.utp.quesale.dto.PerfilRespuesta;
import com.utp.quesale.mapper.PerfilMapper;
import com.utp.quesale.model.Visibilidad;
import com.utp.quesale.service.EstudianteService;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link EstudianteService}: solo expone perfiles públicos y limita el tamaño del resultado.
 */
@Service
@Transactional(readOnly = true)
public class EstudianteServiceImpl implements EstudianteService {

    private static final int MAXIMO = 50;

    private final PerfilDao perfiles;

    /**
     * Crea el servicio con el acceso a perfiles.
     *
     * @param perfiles acceso a perfiles
     */
    public EstudianteServiceImpl(PerfilDao perfiles) {
        this.perfiles = perfiles;
    }

    @Override
    public List<PerfilRespuesta> buscar(Long solicitanteId, Long universidadId, String carrera, Integer ciclo,
                                        Long interesId, Long habilidadId) {
        String texto = StringUtils.trimToNull(carrera);
        return perfiles.buscar(universidadId, texto, ciclo, interesId, habilidadId).stream()
                .filter(p -> p.getVisibilidad() == Visibilidad.PUBLICO)
                .filter(p -> !p.getEstudiante().getId().equals(solicitanteId))
                .limit(MAXIMO)
                .map(PerfilMapper::completo)
                .toList();
    }
}
