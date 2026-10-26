package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.utp.quesale.dao.InteresDao;
import com.utp.quesale.model.*;

/**
 * Implementación de InteresDao con Spring Data JPA.
 */
@Repository
public class JpaInteresDao implements InteresDao {

    private final InteresRepositorioJpa repositorio;

    public JpaInteresDao(InteresRepositorioJpa repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Interes guardar(Interes interes) {
        return repositorio.save(interes);
    }

    @Override
    public Optional<Interes> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public List<Interes> listar() {
        return repositorio.findAll();
    }

    @Override
    public List<Interes> buscarPorIds(Collection<Long> ids) {
        return repositorio.findAllById(ids);
    }
}
