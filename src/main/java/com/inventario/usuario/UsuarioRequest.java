package com.inventario.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank @Size(max = 30) String nombre,
        @NotBlank @Size(min = 8, max = 50) String clave,
        @NotNull Rol rol) {
}
