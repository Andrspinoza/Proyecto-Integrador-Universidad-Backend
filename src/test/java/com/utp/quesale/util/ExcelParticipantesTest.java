package com.utp.quesale.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.utp.quesale.dto.ParticipanteRespuesta;
import com.utp.quesale.model.EstadoParticipacion;
import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.List;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

class ExcelParticipantesTest {

    private ParticipanteRespuesta participante(String nombres) {
        return new ParticipanteRespuesta(1L, 2L, nombres, "Quispe", "UTP", EstadoParticipacion.CONFIRMADA,
                Instant.parse("2026-10-20T15:00:00Z"));
    }

    private Sheet hoja(byte[] contenido) throws Exception {
        return new XSSFWorkbook(new ByteArrayInputStream(contenido)).getSheetAt(0);
    }

    @Test
    void generaUnaFilaDeEncabezadoYUnaPorParticipante() throws Exception {
        Sheet hoja = hoja(ExcelParticipantes.generar("Estudio", List.of(participante("Ana"), participante("Luis"))));

        assertThat(hoja.getLastRowNum()).isEqualTo(2);
        assertThat(hoja.getRow(0).getCell(0).getStringCellValue()).isEqualTo("Nombres");
        assertThat(hoja.getRow(1).getCell(0).getStringCellValue()).isEqualTo("Ana");
        assertThat(hoja.getRow(2).getCell(3).getStringCellValue()).isEqualTo("CONFIRMADA");
    }

    @Test
    void sinParticipantesSoloQuedaElEncabezado() throws Exception {
        Sheet hoja = hoja(ExcelParticipantes.generar("Estudio", List.of()));

        assertThat(hoja.getLastRowNum()).isZero();
    }

    @Test
    void usaElTituloComoNombreDeLaHojaSinCaracteresInvalidos() throws Exception {
        byte[] contenido = ExcelParticipantes.generar("Repaso: calculo/algebra [1]", List.of());

        assertThat(new XSSFWorkbook(new ByteArrayInputStream(contenido)).getSheetName(0))
                .doesNotContain(":", "/", "[", "]");
    }

    @Test
    void neutralizaLasFormulasEnLasCeldas() throws Exception {
        Sheet hoja = hoja(ExcelParticipantes.generar("Estudio",
                List.of(participante("=HYPERLINK(\"http://malo.example\",\"clic\")"))));

        assertThat(hoja.getRow(1).getCell(0).getCellType()).isEqualTo(CellType.STRING);
        assertThat(hoja.getRow(1).getCell(0).getStringCellValue()).startsWith("'=");
    }

    @Test
    void celdaSeguraAnteponeComillaAIniciosPeligrosos() {
        assertThat(ExcelParticipantes.celdaSegura("=1+1")).isEqualTo("'=1+1");
        assertThat(ExcelParticipantes.celdaSegura("+52")).isEqualTo("'+52");
        assertThat(ExcelParticipantes.celdaSegura("-1")).isEqualTo("'-1");
        assertThat(ExcelParticipantes.celdaSegura("@cmd")).isEqualTo("'@cmd");
        assertThat(ExcelParticipantes.celdaSegura("\tfila")).isEqualTo("'\tfila");
    }

    @Test
    void celdaSeguraDejaIgualElTextoNormalYManejaNulos() {
        assertThat(ExcelParticipantes.celdaSegura("Ana Quispe")).isEqualTo("Ana Quispe");
        assertThat(ExcelParticipantes.celdaSegura(null)).isEmpty();
        assertThat(ExcelParticipantes.celdaSegura("")).isEmpty();
    }
}
