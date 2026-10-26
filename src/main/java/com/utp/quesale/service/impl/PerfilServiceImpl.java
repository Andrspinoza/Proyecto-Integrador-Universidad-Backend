package com.utp.quesale.service.impl;

import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.HabilidadDao;
import com.utp.quesale.dao.InteresDao;
import com.utp.quesale.dao.PerfilDao;
import com.utp.quesale.dto.ItemCatalogo;
import com.utp.quesale.dto.PerfilRequest;
import com.utp.quesale.dto.PerfilRespuesta;
import com.utp.quesale.service.PerfilService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link PerfilService}.
 */
@Service
public class PerfilServiceImpl implements PerfilService {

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
    }

    @Override
    public PerfilRespuesta obtenerPropio(Long estudianteId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PerfilRespuesta actualizar(Long estudianteId, PerfilRequest solicitud) {
        throw new UnsupportedOperationException();
    }

    @Override
    public PerfilRespuesta verDe(Long solicitanteId, Long estudianteId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<ItemCatalogo> intereses() {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<ItemCatalogo> habilidades() {
        throw new UnsupportedOperationException();
    }
}
