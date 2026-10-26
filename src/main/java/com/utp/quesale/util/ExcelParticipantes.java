package com.utp.quesale.util;

import com.google.common.base.Preconditions;
import com.utp.quesale.dto.ParticipanteRespuesta;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Genera el archivo Excel con los participantes de un meetup, sin permitir que el texto se interprete como fórmula.
 */
public final class ExcelParticipantes {

    private static final String[] ENCABEZADOS = {"Nombres", "Apellidos", "Universidad", "Estado", "Registrada"};
    private static final String PELIGROSOS = "=+-@\t\r";

    private ExcelParticipantes() {
    }

    /**
     * Construye un libro .xlsx con una fila por participante.
     *
     * @param tituloMeetup título del meetup, usado como nombre de la hoja
     * @param participantes participantes a exportar
     * @return contenido del archivo .xlsx
     */
    public static byte[] generar(String tituloMeetup, List<ParticipanteRespuesta> participantes) {
        Preconditions.checkNotNull(participantes, "participantes");
        try (Workbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            String nombreHoja = WorkbookUtil.createSafeSheetName(StringUtils.defaultIfBlank(tituloMeetup,
                    "Participantes"));
            Sheet hoja = libro.createSheet(nombreHoja);
            Row encabezado = hoja.createRow(0);
            CellStyle negrita = libro.createCellStyle();
            Font fuente = libro.createFont();
            fuente.setBold(true);
            negrita.setFont(fuente);
            for (int i = 0; i < ENCABEZADOS.length; i++) {
                encabezado.createCell(i).setCellValue(ENCABEZADOS[i]);
                encabezado.getCell(i).setCellStyle(negrita);
            }
            int fila = 1;
            for (ParticipanteRespuesta p : participantes) {
                Row datos = hoja.createRow(fila++);
                datos.createCell(0).setCellValue(celdaSegura(p.nombres()));
                datos.createCell(1).setCellValue(celdaSegura(p.apellidos()));
                datos.createCell(2).setCellValue(celdaSegura(p.universidad()));
                datos.createCell(3).setCellValue(p.estado().name());
                datos.createCell(4).setCellValue(p.registradaEn().toString());
            }
            for (int i = 0; i < ENCABEZADOS.length; i++) {
                hoja.autoSizeColumn(i);
            }
            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo generar el archivo Excel", e);
        }
    }

    /**
     * Neutraliza el texto que Excel podría interpretar como una fórmula.
     *
     * @param valor texto original
     * @return texto seguro para una celda
     */
    public static String celdaSegura(String valor) {
        if (StringUtils.isEmpty(valor)) {
            return "";
        }
        return PELIGROSOS.indexOf(valor.charAt(0)) >= 0 ? "'" + valor : valor;
    }
}
