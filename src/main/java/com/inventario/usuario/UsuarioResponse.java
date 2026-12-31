package com.inventario.usuario;

/** Lo que se muestra de un usuario. Nunca incluye la clave, ni siquiera cifrada. */
public record UsuarioResponse(Long id, String nombre, Rol rol) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getRol());
    }
}
