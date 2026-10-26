package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.model.*;

/**
 * Implementación de EstudianteDao con Spring Data JPA.
 */
@Repository
public class JpaEstudianteDao implements EstudianteDao {

    private final EstudianteRepositorioJpa repositorio;

    public JpaEstudianteDao(EstudianteRepositorioJpa repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Estudiante guardar(Estudiante estudiante) {
        return repositorio.save(estudiante);
    }

    @Override
    public Optional<Estudiante> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public Optional<Estudiante> buscarPorCuentaId(Long cuentaId) {
        return repositorio.findByCuentaId(cuentaId);
    }
}
