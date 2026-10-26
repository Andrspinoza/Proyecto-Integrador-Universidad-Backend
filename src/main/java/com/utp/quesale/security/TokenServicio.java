package com.utp.quesale.security;

import com.utp.quesale.model.Cuenta;

/**
 * Emite tokens de acceso para las cuentas autenticadas.
 */
public interface TokenServicio {

    /**
     * Emite un token firmado para la cuenta.
     *
     * @param cuenta cuenta autenticada
     * @param estudianteId identificador del estudiante asociado a la cuenta
     * @return token emitido con su vigencia
     */
    TokenEmitido emitir(Cuenta cuenta, Long estudianteId);
}
