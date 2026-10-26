package com.utp.quesale.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Solicitud de conexión entre dos estudiantes y su estado.
 */
@Entity
@Table(name = "conexion", uniqueConstraints = @UniqueConstraint(name = "uk_conexion_solicitante_destinatario", columnNames = {"solicitante_id", "destinatario_id"}))
public class Conexion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Estudiante solicitante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destinatario_id", nullable = false)
    private Estudiante destinatario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoConexion estado;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;

    /** Constructor requerido por JPA. */
    public Conexion() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Estudiante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Estudiante solicitante) {
        this.solicitante = solicitante;
    }

    public Estudiante getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(Estudiante destinatario) {
        this.destinatario = destinatario;
    }

    public EstadoConexion getEstado() {
        return estado;
    }

    public void setEstado(EstadoConexion estado) {
        this.estado = estado;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }

    public void setCreadaEn(Instant creadaEn) {
        this.creadaEn = creadaEn;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Conexion that)) {
            return false;
        }
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
