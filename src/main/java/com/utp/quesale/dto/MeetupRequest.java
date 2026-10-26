package com.utp.quesale.dto;

import com.utp.quesale.model.TipoMeetup;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Datos para crear o modificar un meetup.
 *
 * @param titulo título corto
 * @param descripcion detalle del encuentro
 * @param tipo académico o social
 * @param fechaHora fecha y hora del encuentro, siempre futura
 * @param lugar lugar de encuentro
 * @param cupoMaximo cantidad máxima de participantes confirmados
 */
public record MeetupRequest(
        @NotBlank @Size(max = 80) String titulo,
        @Size(max = 1000) String descripcion,
        @NotNull TipoMeetup tipo,
        @NotNull LocalDateTime fechaHora,
        @NotBlank @Size(max = 150) String lugar,
        @NotNull @Min(2) @Max(50) Integer cupoMaximo) {
}
