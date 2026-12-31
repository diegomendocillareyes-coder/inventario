package com.inventario.producto;

import com.inventario.error.ConflictoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

/** Cada objeto Producto es una fila de la tabla "producto". */
@Entity
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    // BigDecimal y no double: double redondea mal el dinero
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    // Empieza en 0. Solo cambia con agregarStock y retirarStock
    @Column(nullable = false)
    private int stock = 0;

    @Column(nullable = false)
    private int stockMinimo;

    // JPA necesita un constructor vacío
    protected Producto() {
    }

    public Producto(String codigo, String nombre, BigDecimal precio, int stockMinimo) {
        actualizar(codigo, nombre, precio, stockMinimo);
    }

    public void actualizar(String codigo, String nombre, BigDecimal precio, int stockMinimo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.stockMinimo = stockMinimo;
    }

    public void agregarStock(int cantidad) {
        stock += cantidad;
    }

    public void retirarStock(int cantidad) {
        if (cantidad > stock) {
            throw new ConflictoException("Stock insuficiente: quedan " + stock);
        }
        stock -= cantidad;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }
}
