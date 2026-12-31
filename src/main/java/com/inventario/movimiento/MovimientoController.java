package com.inventario.movimiento;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** No hay editar ni eliminar: un error se corrige con otro movimiento. */
@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {

    private final MovimientoService servicio;

    public MovimientoController(MovimientoService servicio) {
        this.servicio = servicio;
    }

    // Principal es quien inició sesión. Sale del token, así nadie puede hacerse pasar por otro
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoResponse registrar(@Valid @RequestBody MovimientoRequest datos, Principal quien) {
        return servicio.registrar(datos, quien.getName());
    }

    // Ejemplo: /api/movimientos?productoId=1
    @GetMapping
    public List<MovimientoResponse> historial(@RequestParam Long productoId) {
        return servicio.historial(productoId);
    }
}
