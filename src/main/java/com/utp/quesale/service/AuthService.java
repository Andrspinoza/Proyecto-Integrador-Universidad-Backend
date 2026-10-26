package com.utp.quesale.service;

import com.utp.quesale.dto.AuthRespuesta;
import com.utp.quesale.dto.LoginRequest;
import com.utp.quesale.dto.RegistroRequest;
import com.utp.quesale.dto.UsuarioRespuesta;

/**
 * Registro, inicio de sesión y consulta del usuario autenticado.
 */
public interface AuthService {

    /**
     * Registra a un estudiante validando que su correo pertenezca a la universidad elegida.
     *
     * @param solicitud datos del registro
     * @return token y datos del usuario recién creado
     */
    AuthRespuesta registrar(RegistroRequest solicitud);

    /**
     * Autentica con correo y contraseña.
     *
     * @param solicitud credenciales
     * @return token y datos del usuario
     */
    AuthRespuesta iniciarSesion(LoginRequest solicitud);

    /**
     * Devuelve los datos del usuario autenticado.
     *
     * @param cuentaId identificador de la cuenta
     * @return datos públicos del usuario
     */
    UsuarioRespuesta usuarioActual(Long cuentaId);
}
