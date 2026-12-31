package com.inventario.movimiento;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Lo que envía el usuario para registrar una entrada o salida. */
public record MovimientoRequest(
        @NotNull Long productoId,
        @NotNull TipoMovimiento tipo,
        @NotNull @Positive @Max(100_000) Integer cantidad) {
}
