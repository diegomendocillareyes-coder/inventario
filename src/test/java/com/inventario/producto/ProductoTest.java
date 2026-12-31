package com.inventario.producto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.inventario.error.ConflictoException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Prueba unitaria: revisa una sola clase, sin Spring ni base de datos. */
class ProductoTest {

    private final Producto producto = new Producto("GAS-001", "Gaseosa", new BigDecimal("3.50"), 10);

    @Test
    void empiezaSinStock() {
        assertEquals(0, producto.getStock());
    }

    @Test
    void retirarDescuentaDelStock() {
        producto.agregarStock(20);
        producto.retirarStock(5);

        assertEquals(15, producto.getStock());
    }

    @Test
    void sePuedeRetirarTodo() {
        producto.agregarStock(20);
        producto.retirarStock(20);

        assertEquals(0, producto.getStock());
    }

    @Test
    void noSePuedeRetirarMasDeLoQueHay() {
        producto.agregarStock(3);

        assertThrows(ConflictoException.class, () -> producto.retirarStock(4));
        assertEquals(3, producto.getStock());
    }
}
