package com.utp.quesale.controller;

import com.utp.quesale.dto.ArchivoGenerado;
import com.utp.quesale.service.ReporteService;
import com.utp.quesale.util.Identidad;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Descarga de reportes de los meetups.
 */
@RestController
@RequestMapping("/api/v1/meetups")
@Tag(name = "Reportes")
public class ReporteController {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ReporteService reportes;

    /**
     * Crea el controlador con el servicio de reportes.
     *
     * @param reportes servicio de reportes
     */
    public ReporteController(ReporteService reportes) {
        this.reportes = reportes;
    }

    /**
     * Descarga en Excel los participantes de un meetup; solo el organizador puede hacerlo.
     *
     * @param jwt token del usuario
     * @param id meetup a exportar
     * @return archivo .xlsx
     */
    @GetMapping("/{id}/participantes/exportar")
    @Operation(summary = "Exportar los participantes de mi meetup a Excel")
    public ResponseEntity<byte[]> exportar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        ArchivoGenerado archivo = reportes.participantesExcel(Identidad.estudianteId(jwt), id);
        return ResponseEntity.ok()
                .contentType(XLSX)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(archivo.nombre()).build().toString())
                .body(archivo.contenido());
    }
}
