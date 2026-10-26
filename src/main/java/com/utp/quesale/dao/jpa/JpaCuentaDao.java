package com.utp.quesale.dao.jpa;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import com.utp.quesale.dao.CuentaDao;
import com.utp.quesale.model.*;

/**
 * Implementación de CuentaDao con Spring Data JPA.
 */
@Repository
public class JpaCuentaDao implements CuentaDao {

    private final CuentaRepositorioJpa repositorio;

    public JpaCuentaDao(CuentaRepositorioJpa repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Cuenta guardar(Cuenta cuenta) {
        return repositorio.save(cuenta);
    }

    @Override
    public Optional<Cuenta> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public Optional<Cuenta> buscarPorCorreo(String correo) {
        return repositorio.findByCorreo(correo);
    }

    @Override
    public boolean existePorCorreo(String correo) {
        return repositorio.existsByCorreo(correo);
    }
}
