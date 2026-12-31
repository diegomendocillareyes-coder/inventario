package com.inventario.seguridad;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String nombre, @NotBlank String clave) {
}
