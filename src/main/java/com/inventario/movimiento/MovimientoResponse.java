package com.inventario.movimiento;

import java.time.Instant;

/** Lo que devuelve la API: solo los datos útiles del movimiento y de su producto. */
public record MovimientoResponse(
        Long id,
        Long productoId,
        String producto,
        TipoMovimiento tipo,
        int cantidad,
        int stockResultante,
        String usuario,
        Instant fecha) {

    public static MovimientoResponse de(Movimiento m) {
        return new MovimientoResponse(
                m.getId(),
                m.getProducto().getId(),
                m.getProducto().getNombre(),
                m.getTipo(),
                m.getCantidad(),
                m.getStockResultante(),
                m.getUsuario() == null ? null : m.getUsuario().getNombre(),
                m.getFecha());
    }
}
