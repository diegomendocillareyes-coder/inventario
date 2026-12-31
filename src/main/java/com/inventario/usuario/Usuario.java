package com.inventario.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String nombre;

    // La clave cifrada con BCrypt. La original no se guarda en ningún lado
    @Column(nullable = false)
    private String claveCifrada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    protected Usuario() {
    }

    public Usuario(String nombre, String claveCifrada, Rol rol) {
        this.nombre = nombre;
        this.claveCifrada = claveCifrada;
        this.rol = rol;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getClaveCifrada() {
        return claveCifrada;
    }

    public Rol getRol() {
        return rol;
    }
}
