package com.utp.quesale.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.HabilidadDao;
import com.utp.quesale.dao.InteresDao;
import com.utp.quesale.dao.PerfilDao;
import com.utp.quesale.dto.ItemCatalogo;
import com.utp.quesale.dto.PerfilRequest;
import com.utp.quesale.dto.PerfilRespuesta;
import com.utp.quesale.exception.RecursoNoEncontradoException;
import com.utp.quesale.exception.ReglaNegocioException;
import com.utp.quesale.model.Estudiante;
import com.utp.quesale.model.Habilidad;
import com.utp.quesale.model.Interes;
import com.utp.quesale.model.Perfil;
import com.utp.quesale.model.Universidad;
import com.utp.quesale.model.Visibilidad;
import com.utp.quesale.service.impl.PerfilServiceImpl;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PerfilServiceTest {

    @Mock
    private PerfilDao perfiles;
    @Mock
    private EstudianteDao estudiantes;
    @Mock
    private InteresDao intereses;
    @Mock
    private HabilidadDao habilidades;

    private PerfilService servicio;
    private Estudiante ana;
    private Estudiante luis;
    private Interes musica;

    @BeforeEach
    void preparar() {
        servicio = new PerfilServiceImpl(perfiles, estudiantes, intereses, habilidades);
        Universidad utp = new Universidad();
        utp.setId(1L);
        utp.setNombre("UTP");
        ana = estudiante(1L, "Ana", utp);
        luis = estudiante(2L, "Luis", utp);
        musica = new Interes();
        musica.setId(7L);
        musica.setNombre("Musica");
        when(estudiantes.buscarPorId(1L)).thenReturn(Optional.of(ana));
        when(estudiantes.buscarPorId(2L)).thenReturn(Optional.of(luis));
        when(perfiles.guardar(any(Perfil.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Estudiante estudiante(Long id, String nombres, Universidad universidad) {
        Estudiante e = new Estudiante();
        e.setId(id);
        e.setNombres(nombres);
        e.setApellidos("Prueba");
        e.setUniversidad(universidad);
        return e;
    }

    private Perfil perfil(Estudiante dueno, Visibilidad visibilidad) {
        Perfil p = new Perfil();
        p.setEstudiante(dueno);
        p.setCarrera("Ingenieria de Sistemas");
        p.setCiclo(7);
        p.setDescripcion("Me gusta programar");
        p.setVisibilidad(visibilidad);
        p.getIntereses().add(musica);
        return p;
    }

    @Test
    void creaUnPerfilPublicoVacioSiElEstudianteAunNoTieneUno() {
        when(perfiles.buscarPorEstudianteId(1L)).thenReturn(Optional.empty());

        PerfilRespuesta respuesta = servicio.obtenerPropio(1L);

        assertThat(respuesta.estudianteId()).isEqualTo(1L);
        assertThat(respuesta.visibilidad()).isEqualTo(Visibilidad.PUBLICO);
        assertThat(respuesta.intereses()).isEmpty();
        assertThat(respuesta.restringido()).isFalse();
    }

    @Test
    void devuelveElPerfilPropioCompleto() {
        when(perfiles.buscarPorEstudianteId(1L)).thenReturn(Optional.of(perfil(ana, Visibilidad.PRIVADO)));

        PerfilRespuesta respuesta = servicio.obtenerPropio(1L);

        assertThat(respuesta.carrera()).isEqualTo("Ingenieria de Sistemas");
        assertThat(respuesta.intereses()).extracting(ItemCatalogo::nombre).containsExactly("Musica");
        assertThat(respuesta.restringido()).isFalse();
    }

    @Test
    void actualizaLosDatosYLosCatalogosElegidos() {
        when(perfiles.buscarPorEstudianteId(1L)).thenReturn(Optional.of(perfil(ana, Visibilidad.PUBLICO)));
        when(intereses.buscarPorIds(Set.of(7L))).thenReturn(List.of(musica));
        when(habilidades.buscarPorIds(Set.of())).thenReturn(List.<Habilidad>of());
        PerfilRequest solicitud = new PerfilRequest("Derecho", 3, "Hola", Visibilidad.PRIVADO, Set.of(7L), Set.of());

        PerfilRespuesta respuesta = servicio.actualizar(1L, solicitud);

        assertThat(respuesta.carrera()).isEqualTo("Derecho");
        assertThat(respuesta.ciclo()).isEqualTo(3);
        assertThat(respuesta.visibilidad()).isEqualTo(Visibilidad.PRIVADO);
        assertThat(respuesta.intereses()).hasSize(1);
    }

    @Test
    void rechazaUnInteresQueNoExiste() {
        when(perfiles.buscarPorEstudianteId(1L)).thenReturn(Optional.of(perfil(ana, Visibilidad.PUBLICO)));
        when(intereses.buscarPorIds(Set.of(7L, 99L))).thenReturn(List.of(musica));
        PerfilRequest solicitud = new PerfilRequest("Derecho", 3, "Hola", Visibilidad.PUBLICO, Set.of(7L, 99L), null);

        assertThatThrownBy(() -> servicio.actualizar(1L, solicitud)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void muestraElPerfilPublicoCompletoAOtroEstudiante() {
        when(perfiles.buscarPorEstudianteId(2L)).thenReturn(Optional.of(perfil(luis, Visibilidad.PUBLICO)));

        PerfilRespuesta respuesta = servicio.verDe(1L, 2L);

        assertThat(respuesta.carrera()).isEqualTo("Ingenieria de Sistemas");
        assertThat(respuesta.restringido()).isFalse();
    }

    @Test
    void ocultaLosDetallesDeUnPerfilPrivadoAOtroEstudiante() {
        when(perfiles.buscarPorEstudianteId(2L)).thenReturn(Optional.of(perfil(luis, Visibilidad.PRIVADO)));

        PerfilRespuesta respuesta = servicio.verDe(1L, 2L);

        assertThat(respuesta.nombres()).isEqualTo("Luis");
        assertThat(respuesta.restringido()).isTrue();
        assertThat(respuesta.carrera()).isNull();
        assertThat(respuesta.descripcion()).isNull();
        assertThat(respuesta.intereses()).isEmpty();
    }

    @Test
    void elDuenoVeSuPerfilPrivadoCompleto() {
        when(perfiles.buscarPorEstudianteId(1L)).thenReturn(Optional.of(perfil(ana, Visibilidad.PRIVADO)));

        PerfilRespuesta respuesta = servicio.verDe(1L, 1L);

        assertThat(respuesta.restringido()).isFalse();
        assertThat(respuesta.carrera()).isNotNull();
    }

    @Test
    void fallaSiElEstudianteConsultadoNoExiste() {
        when(estudiantes.buscarPorId(50L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.verDe(1L, 50L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void listaLosInteresesOrdenadosPorNombre() {
        Interes arte = new Interes();
        arte.setId(1L);
        arte.setNombre("Arte");
        when(intereses.listar()).thenReturn(List.of(musica, arte));

        assertThat(servicio.intereses()).extracting(ItemCatalogo::nombre).containsExactly("Arte", "Musica");
    }
}
