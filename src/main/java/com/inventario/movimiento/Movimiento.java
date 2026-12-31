package com.inventario.movimiento;

import com.inventario.producto.Producto;
import com.inventario.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

/** Una entrada o salida de un producto. Se crea y no se modifica: es el historial. */
@Entity
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchos movimientos pertenecen a un producto (clave foránea producto_id)
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    // Quién lo hizo. Está vacío en los movimientos anteriores al login
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    // Guarda el texto "ENTRADA" o "SALIDA"
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private int cantidad;

    // Cuánto quedó después de este movimiento
    @Column(nullable = false)
    private int stockResultante;

    @Column(nullable = false)
    private Instant fecha;

    protected Movimiento() {
    }

    public Movimiento(Producto producto, Usuario usuario, TipoMovimiento tipo, int cantidad) {
        this.producto = producto;
        this.usuario = usuario;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.stockResultante = producto.getStock();
        this.fecha = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Producto getProducto() {
        return producto;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getStockResultante() {
        return stockResultante;
    }

    public Instant getFecha() {
        return fecha;
    }
}
