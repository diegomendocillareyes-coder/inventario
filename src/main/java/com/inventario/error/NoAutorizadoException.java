package com.inventario.error;

/** Error 401: usuario o clave incorrectos. */
public class NoAutorizadoException extends RuntimeException {

    public NoAutorizadoException(String mensaje) {
        super(mensaje);
    }
}
