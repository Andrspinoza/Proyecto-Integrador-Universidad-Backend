package com.utp.quesale.service.impl;

import com.utp.quesale.dao.PerfilDao;
import com.utp.quesale.dto.PerfilRespuesta;
import com.utp.quesale.service.EstudianteService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link EstudianteService}.
 */
@Service
public class EstudianteServiceImpl implements EstudianteService {

    /**
     * Crea el servicio con el acceso a perfiles.
     *
     * @param perfiles acceso a perfiles
     */
    public EstudianteServiceImpl(PerfilDao perfiles) {
    }

    @Override
    public List<PerfilRespuesta> buscar(Long solicitanteId, Long universidadId, String carrera, Integer ciclo,
                                        Long interesId, Long habilidadId) {
        throw new UnsupportedOperationException();
    }
}
