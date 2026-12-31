package com.inventario.movimiento;

import com.inventario.error.NoAutorizadoException;
import com.inventario.producto.Producto;
import com.inventario.producto.ProductoService;
import com.inventario.usuario.Usuario;
import com.inventario.usuario.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimientoService {

    private final MovimientoRepository repositorio;
    private final ProductoService productos;
    private final UsuarioRepository usuarios;

    public MovimientoService(MovimientoRepository repositorio, ProductoService productos,
            UsuarioRepository usuarios) {
        this.repositorio = repositorio;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    /**
     * Cambia el stock y guarda el movimiento.
     * Con @Transactional se hacen las dos cosas o ninguna: si algo falla, todo se deshace.
     */
    @Transactional
    public MovimientoResponse registrar(MovimientoRequest datos, String nombreUsuario) {
        Usuario usuario = usuarios.findByNombre(nombreUsuario)
                .orElseThrow(() -> new NoAutorizadoException("El usuario ya no existe"));
        Producto producto = productos.buscarParaModificar(datos.productoId());

        if (datos.tipo() == TipoMovimiento.ENTRADA) {
            producto.agregarStock(datos.cantidad());
        } else {
            producto.retirarStock(datos.cantidad());
        }

        // El producto no necesita save(): JPA detecta el cambio y lo guarda al terminar
        Movimiento movimiento = new Movimiento(producto, usuario, datos.tipo(), datos.cantidad());
        return MovimientoResponse.de(repositorio.save(movimiento));
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> historial(Long productoId) {
        productos.buscar(productoId);
        return repositorio.findByProductoIdOrderByIdDesc(productoId).stream()
                .map(MovimientoResponse::de)
                .toList();
    }
}
