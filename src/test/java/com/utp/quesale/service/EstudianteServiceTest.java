package com.utp.quesale.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.utp.quesale.dao.PerfilDao;
import com.utp.quesale.dto.PerfilRespuesta;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Perfil;
import com.utp.quesale.model.Universidad;
import com.utp.quesale.model.Visibilidad;
import com.utp.quesale.service.impl.EstudianteServiceImpl;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EstudianteServiceTest {

    @Mock
    private PerfilDao perfiles;

    private EstudianteService servicio;
    private Universidad utp;

    @BeforeEach
    void preparar() {
        servicio = new EstudianteServiceImpl(perfiles);
        utp = new Universidad();
        utp.setId(1L);
        utp.setNombre("UTP");
    }

    private Perfil perfil(Long estudianteId, Visibilidad visibilidad) {
        Estudiante e = new Estudiante();
        e.setId(estudianteId);
        e.setNombres("Est" + estudianteId);
        e.setApellidos("Prueba");
        e.setUniversidad(utp);
        Perfil p = new Perfil();
        p.setEstudiante(e);
        p.setCarrera("Sistemas");
        p.setCiclo(5);
        p.setVisibilidad(visibilidad);
        return p;
    }

    @Test
    void entregaSoloLosPerfilesPublicos() {
        when(perfiles.buscar(null, null, null, null, null))
                .thenReturn(List.of(perfil(2L, Visibilidad.PUBLICO), perfil(3L, Visibilidad.PRIVADO)));

        List<PerfilRespuesta> resultado = servicio.buscar(1L, null, null, null, null, null);

        assertThat(resultado).extracting(PerfilRespuesta::estudianteId).containsExactly(2L);
    }

    @Test
    void noIncluyeAlQuienBusca() {
        when(perfiles.buscar(null, null, null, null, null))
                .thenReturn(List.of(perfil(1L, Visibilidad.PUBLICO), perfil(2L, Visibilidad.PUBLICO)));

        List<PerfilRespuesta> resultado = servicio.buscar(1L, null, null, null, null, null);

        assertThat(resultado).extracting(PerfilRespuesta::estudianteId).containsExactly(2L);
    }

    @Test
    void trasladaLosFiltrosAlAccesoADatos() {
        servicio.buscar(1L, 4L, "Sistemas", 7, 8L, 9L);

        verify(perfiles).buscar(4L, "Sistemas", 7, 8L, 9L);
    }

    @Test
    void ignoraUnaCarreraEnBlanco() {
        servicio.buscar(1L, null, "   ", null, null, null);

        verify(perfiles).buscar(null, null, null, null, null);
    }

    @Test
    void limitaElResultadoACincuentaPerfiles() {
        List<Perfil> muchos = new ArrayList<>();
        for (long i = 2; i < 100; i++) {
            muchos.add(perfil(i, Visibilidad.PUBLICO));
        }
        when(perfiles.buscar(null, null, null, null, null)).thenReturn(muchos);

        assertThat(servicio.buscar(1L, null, null, null, null, null)).hasSize(50);
    }
}
