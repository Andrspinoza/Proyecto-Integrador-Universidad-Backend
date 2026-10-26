package com.utp.quesale.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Universidad que agrupa a una comunidad de estudiantes.
 */
@Entity
@Table(name = "universidad")
public class Universidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 150)
    private String nombre;

    @NotBlank
    @Column(name = "dominio_correo", nullable = false, unique = true, length = 100)
    private String dominioCorreo;

    /** Constructor requerido por JPA. */
    public Universidad() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDominioCorreo() {
        return dominioCorreo;
    }

    public void setDominioCorreo(String dominioCorreo) {
        this.dominioCorreo = dominioCorreo;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Universidad that)) {
            return false;
        }
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
