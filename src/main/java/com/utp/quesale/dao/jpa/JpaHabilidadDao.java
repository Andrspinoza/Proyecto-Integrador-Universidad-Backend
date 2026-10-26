package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.utp.quesale.dao.HabilidadDao;
import com.utp.quesale.model.*;

/**
 * Implementación de HabilidadDao con Spring Data JPA.
 */
@Repository
public class JpaHabilidadDao implements HabilidadDao {

    private final HabilidadRepositorioJpa repositorio;

    public JpaHabilidadDao(HabilidadRepositorioJpa repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Habilidad guardar(Habilidad habilidad) {
        return repositorio.save(habilidad);
    }

    @Override
    public Optional<Habilidad> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public List<Habilidad> listar() {
        return repositorio.findAll();
    }

    @Override
    public List<Habilidad> buscarPorIds(Collection<Long> ids) {
        return repositorio.findAllById(ids);
    }
}
