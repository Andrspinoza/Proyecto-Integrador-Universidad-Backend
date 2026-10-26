package com.utp.quesale.util;

import com.utp.quesale.dto.ParticipanteRespuesta;
import java.util.List;

/**
 * Genera el archivo Excel con los participantes de un meetup.
 */
public final class ExcelParticipantes {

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
        throw new UnsupportedOperationException();
    }

    /**
     * Neutraliza el texto que Excel podría interpretar como una fórmula.
     *
     * @param valor texto original
     * @return texto seguro para una celda
     */
    public static String celdaSegura(String valor) {
        throw new UnsupportedOperationException();
    }
}
