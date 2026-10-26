package com.utp.quesale.dao;

import com.utp.quesale.model.Cuenta;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.EstadoMeetup;
import com.utp.quesale.model.Meetup;
import com.utp.quesale.model.Perfil;
import com.utp.quesale.model.Rol;
import com.utp.quesale.model.TipoMeetup;
import com.utp.quesale.model.Universidad;
import com.utp.quesale.model.Visibilidad;
import java.time.Instant;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.stereotype.Repository;

@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Repository.class))
abstract class DaoPruebaBase {

    @Autowired
    protected TestEntityManager em;
    @Autowired
    protected UniversidadDao universidades;
    @Autowired
    protected CuentaDao cuentas;
    @Autowired
    protected EstudianteDao estudiantes;
    @Autowired
    protected PerfilDao perfiles;
    @Autowired
    protected InteresDao intereses;
    @Autowired
    protected HabilidadDao habilidades;
    @Autowired
    protected MeetupDao meetups;
    @Autowired
    protected ParticipacionDao participaciones;
    @Autowired
    protected ConexionDao conexiones;

    protected Universidad universidad(String nombre, String dominio) {
        Universidad u = new Universidad();
        u.setNombre(nombre);
        u.setDominioCorreo(dominio);
        return universidades.guardar(u);
    }

    protected Cuenta cuenta(String correo) {
        Cuenta c = new Cuenta();
        c.setCorreo(correo);
        c.setPasswordHash("{bcrypt}hash-de-prueba");
        c.setRol(Rol.ESTUDIANTE);
        c.setActiva(true);
        c.setCreadaEn(Instant.now());
        return cuentas.guardar(c);
    }

    protected Estudiante estudiante(Universidad universidad, String correo, String nombres) {
        Estudiante e = new Estudiante();
        e.setCuenta(cuenta(correo));
        e.setUniversidad(universidad);
        e.setNombres(nombres);
        e.setApellidos("Prueba");
        return estudiantes.guardar(e);
    }

    protected Perfil perfil(Estudiante estudiante, String carrera, int ciclo) {
        Perfil p = new Perfil();
        p.setEstudiante(estudiante);
        p.setCarrera(carrera);
        p.setCiclo(ciclo);
        p.setVisibilidad(Visibilidad.PUBLICO);
        return perfiles.guardar(p);
    }

    protected Meetup meetup(Estudiante organizador, String titulo, TipoMeetup tipo, LocalDateTime fecha, int cupo) {
        Meetup m = new Meetup();
        m.setTitulo(titulo);
        m.setDescripcion("Descripcion de " + titulo);
        m.setTipo(tipo);
        m.setFechaHora(fecha);
        m.setLugar("Aula B-402");
        m.setCupoMaximo(cupo);
        m.setEstado(EstadoMeetup.PROGRAMADO);
        m.setOrganizador(organizador);
        m.setUniversidad(organizador.getUniversidad());
        m.setCreadoEn(Instant.now());
        return meetups.guardar(m);
    }
}
