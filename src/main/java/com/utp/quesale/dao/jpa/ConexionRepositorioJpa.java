package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.utp.quesale.model.*;

/**
 * Repositorio de Spring Data para conexion; lo usa ConexionDao.
 */
public interface ConexionRepositorioJpa extends JpaRepository<Conexion, Long> {

    @Query("select c from Conexion c where (c.solicitante.id = :a and c.destinatario.id = :b) or (c.solicitante.id = :b and c.destinatario.id = :a)")
    Optional<Conexion> buscarEntre(@Param("a") Long estudianteA, @Param("b") Long estudianteB);

    List<Conexion> findByDestinatarioIdAndEstadoOrderByCreadaEnDesc(Long destinatarioId, EstadoConexion estado);

    @Query("select c from Conexion c where c.estado = com.utp.quesale.model.EstadoConexion.ACEPTADA and (c.solicitante.id = :id or c.destinatario.id = :id) order by c.creadaEn desc")
    List<Conexion> listarAceptadasDe(@Param("id") Long estudianteId);

    List<Conexion> findBySolicitanteIdOrderByCreadaEnDesc(Long solicitanteId);
}
