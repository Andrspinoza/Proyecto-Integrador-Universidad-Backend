package com.utp.quesale.service.impl;

import com.google.common.collect.ImmutableList;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.dto.UniversidadRespuesta;
import com.utp.quesale.model.Universidad;
import com.utp.quesale.service.UniversidadService;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link UniversidadService}.
 */
@Service
@Transactional(readOnly = true)
public class UniversidadServiceImpl implements UniversidadService {

    private final UniversidadDao universidades;

    /**
     * Crea el servicio con su acceso a datos.
     *
     * @param universidades acceso a universidades
     */
    public UniversidadServiceImpl(UniversidadDao universidades) {
        this.universidades = universidades;
    }

    @Override
    public List<UniversidadRespuesta> listar() {
        return universidades.listar().stream()
                .sorted(Comparator.comparing(Universidad::getNombre, String.CASE_INSENSITIVE_ORDER))
                .map(u -> new UniversidadRespuesta(u.getId(), u.getNombre(), u.getDominioCorreo()))
                .collect(ImmutableList.toImmutableList());
    }
}
