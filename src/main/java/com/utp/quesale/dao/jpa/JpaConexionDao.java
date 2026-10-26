package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.utp.quesale.dao.ConexionDao;
import com.utp.quesale.model.*;

/**
 * Implementación de ConexionDao con Spring Data JPA.
 */
@Repository
public class JpaConexionDao implements ConexionDao {

    private final ConexionRepositorioJpa repositorio;

    public JpaConexionDao(ConexionRepositorioJpa repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Conexion guardar(Conexion conexion) {
        return repositorio.save(conexion);
    }

    @Override
    public Optional<Conexion> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public Optional<Conexion> buscarEntre(Long estudianteA, Long estudianteB) {
        return repositorio.buscarEntre(estudianteA, estudianteB);
    }

    @Override
    public List<Conexion> listarPorDestinatarioYEstado(Long destinatarioId, EstadoConexion estado) {
        return repositorio.findByDestinatarioIdAndEstadoOrderByCreadaEnDesc(destinatarioId, estado);
    }

    @Override
    public List<Conexion> listarAceptadasDe(Long estudianteId) {
        return repositorio.listarAceptadasDe(estudianteId);
    }

    @Override
    public List<Conexion> listarEnviadasPor(Long solicitanteId) {
        return repositorio.findBySolicitanteIdOrderByCreadaEnDesc(solicitanteId);
    }
}
