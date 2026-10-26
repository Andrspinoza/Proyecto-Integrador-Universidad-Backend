package com.utp.quesale.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.utp.quesale.dto.ArchivoGenerado;
import com.utp.quesale.dto.MeetupRespuesta;
import com.utp.quesale.dto.ParticipanteRespuesta;
import com.utp.quesale.exception.AccesoDenegadoException;
import com.utp.quesale.model.EstadoParticipacion;
import com.utp.quesale.service.impl.ReporteServiceImpl;
import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.List;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReporteServiceTest {

    @Mock
    private ParticipacionService participaciones;
    @Mock
    private MeetupService meetups;

    private ReporteService servicio;

    @BeforeEach
    void preparar() {
        servicio = new ReporteServiceImpl(participaciones, meetups);
    }

    private MeetupRespuesta meetup() {
        return new MeetupRespuesta(5L, "Estudio de calculo", null, null, null, "Biblioteca", 5, 0, null, 1L,
                "Ana Prueba", "UTP", true, null);
    }

    @Test
    void generaUnXlsxConLosParticipantesYUnNombreDescriptivo() throws Exception {
        when(meetups.obtener(1L, 5L)).thenReturn(meetup());
        when(participaciones.participantes(1L, 5L)).thenReturn(List.of(new ParticipanteRespuesta(9L, 2L, "Luis",
                "Quispe", "UTP", EstadoParticipacion.CONFIRMADA, Instant.parse("2026-10-20T15:00:00Z"))));

        ArchivoGenerado archivo = servicio.participantesExcel(1L, 5L);

        assertThat(archivo.nombre()).isEqualTo("participantes-meetup-5.xlsx");
        XSSFWorkbook libro = new XSSFWorkbook(new ByteArrayInputStream(archivo.contenido()));
        assertThat(libro.getSheetAt(0).getRow(1).getCell(0).getStringCellValue()).isEqualTo("Luis");
    }

    @Test
    void siNoEsElOrganizadorLaExportacionSeDeniega() {
        when(meetups.obtener(2L, 5L)).thenReturn(meetup());
        when(participaciones.participantes(2L, 5L)).thenThrow(new AccesoDenegadoException("Solo el organizador"));

        assertThatThrownBy(() -> servicio.participantesExcel(2L, 5L)).isInstanceOf(AccesoDenegadoException.class);
    }
}
