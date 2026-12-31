package com.inventario.usuario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Al arrancar, si no hay usuarios, crea el primero. Sin él nadie podría entrar. */
@Component
public class AdminInicial implements ApplicationRunner {

    private final UsuarioRepository repositorio;
    private final UsuarioService servicio;
    private final String clave;

    // Usa la variable de entorno ADMIN_PASSWORD; si no existe, "admin123" (solo para tu PC)
    public AdminInicial(UsuarioRepository repositorio, UsuarioService servicio,
            @Value("${ADMIN_PASSWORD:admin123}") String clave) {
        this.repositorio = repositorio;
        this.servicio = servicio;
        this.clave = clave;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repositorio.count() == 0) {
            servicio.crear(new UsuarioRequest("admin", clave, Rol.ADMIN));
        }
    }
}
