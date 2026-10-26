package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.model.*;

/**
 * Implementación de UniversidadDao con Spring Data JPA.
 */
@Repository
public class JpaUniversidadDao implements UniversidadDao {

    private final UniversidadRepositorioJpa repositorio;

    public JpaUniversidadDao(UniversidadRepositorioJpa repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Universidad guardar(Universidad universidad) {
        return repositorio.save(universidad);
    }

    @Override
    public Optional<Universidad> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public Optional<Universidad> buscarPorDominioCorreo(String dominio) {
        return repositorio.findByDominioCorreo(dominio);
    }

    @Override
    public List<Universidad> listar() {
        return repositorio.findAll();
    }

    @Override
    public boolean existePorNombre(String nombre) {
        return repositorio.existsByNombre(nombre);
    }
}
