package com.utp.quesale.dto;

/**
 * Archivo producido por el servidor para descargar.
 *
 * @param nombre nombre sugerido para el archivo
 * @param contenido bytes del archivo
 */
public record ArchivoGenerado(String nombre, byte[] contenido) {
}
