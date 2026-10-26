package com.utp.quesale.service.impl;

import com.utp.quesale.dao.ConexionDao;
import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dto.ConexionRespuesta;
import com.utp.quesale.service.ConexionService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link ConexionService}.
 */
@Service
public class ConexionServiceImpl implements ConexionService {

    /**
     * Crea el servicio con sus colaboradores.
     *
     * @param conexiones acceso a conexiones
     * @param estudiantes acceso a estudiantes
     */
    public ConexionServiceImpl(ConexionDao conexiones, EstudianteDao estudiantes) {
    }

    @Override
    public ConexionRespuesta solicitar(Long solicitanteId, Long destinatarioId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ConexionRespuesta responder(Long estudianteId, Long conexionId, boolean aceptar) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ConexionRespuesta cancelar(Long estudianteId, Long conexionId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<ConexionRespuesta> contactos(Long estudianteId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<ConexionRespuesta> recibidas(Long estudianteId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<ConexionRespuesta> enviadas(Long estudianteId) {
        throw new UnsupportedOperationException();
    }
}
