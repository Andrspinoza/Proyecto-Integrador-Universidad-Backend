package com.utp.quesale.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos para registrar a un estudiante.
 *
 * @param correo correo institucional
 * @param password contraseña en texto plano; solo viaja en la petición y nunca se guarda
 * @param nombres nombres del estudiante
 * @param apellidos apellidos del estudiante
 * @param universidadId universidad a la que pertenece
 */
public record RegistroRequest(
        @NotBlank @Email @Size(max = 150) String correo,
        @NotBlank
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9]).{8,72}$", message = "Minimo 8 caracteres, una mayuscula y un numero")
        String password,
        @NotBlank @Size(max = 100) String nombres,
        @NotBlank @Size(max = 100) String apellidos,
        @NotNull Long universidadId) {
}
