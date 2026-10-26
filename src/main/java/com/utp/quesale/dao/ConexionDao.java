package com.utp.quesale.dao;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.utp.quesale.model.*;

/**
 * Acceso a datos de conexion.
 */
public interface ConexionDao {

    /**
     * Guarda o actualiza una conexión.
     */
    Conexion guardar(Conexion conexion);

    /**
     * Busca una conexión por su identificador.
     */
    Optional<Conexion> buscarPorId(Long id);

    /**
     * Busca la conexión entre dos estudiantes en cualquier sentido.
     */
    Optional<Conexion> buscarEntre(Long estudianteA, Long estudianteB);

    /**
     * Lista las solicitudes recibidas por un estudiante en un estado.
     */
    List<Conexion> listarPorDestinatarioYEstado(Long destinatarioId, EstadoConexion estado);

    /**
     * Lista las conexiones aceptadas de un estudiante.
     */
    List<Conexion> listarAceptadasDe(Long estudianteId);

    /**
     * Lista las solicitudes enviadas por un estudiante.
     */
    List<Conexion> listarEnviadasPor(Long solicitanteId);
}
