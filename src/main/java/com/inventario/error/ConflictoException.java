package com.inventario.error;

/** Error 409: choca con algo que ya existe. */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
