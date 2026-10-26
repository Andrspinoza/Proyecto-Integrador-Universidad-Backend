package com.utp.quesale.service.impl;

import com.utp.quesale.dao.CuentaDao;
import com.utp.quesale.dao.EstudianteDao;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.dto.AuthRespuesta;
import com.utp.quesale.dto.LoginRequest;
import com.utp.quesale.dto.RegistroRequest;
import com.utp.quesale.dto.UsuarioRespuesta;
import com.utp.quesale.security.TokenServicio;
import com.utp.quesale.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Implementación de {@link AuthService}.
 */
public class AuthServiceImpl implements AuthService {

    public AuthServiceImpl(CuentaDao cuentas, EstudianteDao estudiantes, UniversidadDao universidades,
                           PasswordEncoder codificador, TokenServicio tokens) {
    }

    @Override
    public AuthRespuesta registrar(RegistroRequest solicitud) {
        throw new UnsupportedOperationException();
    }

    @Override
    public AuthRespuesta iniciarSesion(LoginRequest solicitud) {
        throw new UnsupportedOperationException();
    }

    @Override
    public UsuarioRespuesta usuarioActual(Long cuentaId) {
        throw new UnsupportedOperationException();
    }
}
