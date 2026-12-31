package com.inventario.seguridad;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {

    private final LoginService servicio;

    public LoginController(LoginService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/api/login")
    @SecurityRequirements // En Swagger, esta ruta no pide token
    public LoginResponse entrar(@Valid @RequestBody LoginRequest datos) {
        return servicio.entrar(datos);
    }
}
