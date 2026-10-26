package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.utp.quesale.dao.PerfilDao;
import com.utp.quesale.model.*;

/**
 * Implementación de PerfilDao con Spring Data JPA.
 */
@Repository
public class JpaPerfilDao implements PerfilDao {

    private final PerfilRepositorioJpa repositorio;

    public JpaPerfilDao(PerfilRepositorioJpa repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Perfil guardar(Perfil perfil) {
        return repositorio.save(perfil);
    }

    @Override
    public Optional<Perfil> buscarPorEstudianteId(Long estudianteId) {
        return repositorio.findByEstudianteId(estudianteId);
    }

    @Override
    public List<Perfil> buscar(Long universidadId, String carrera, Integer ciclo, Long interesId, Long habilidadId) {
        return repositorio.buscar(universidadId, carrera, ciclo, interesId, habilidadId);
    }
}
