package com.inventario.producto;

import com.inventario.error.ConflictoException;
import com.inventario.error.NoEncontradoException;
import com.inventario.movimiento.MovimientoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Aquí van las reglas del negocio. */
@Service
public class ProductoService {

    private final ProductoRepository repositorio;
    private final MovimientoRepository movimientos;

    // Spring crea los repositorios y los pasa aquí (inyección de dependencias)
    public ProductoService(ProductoRepository repositorio, MovimientoRepository movimientos) {
        this.repositorio = repositorio;
        this.movimientos = movimientos;
    }

    public List<Producto> listar() {
        return repositorio.findAll(Sort.by("nombre"));
    }

    public List<Producto> porReponer() {
        return repositorio.buscarPorReponer();
    }

    public Producto buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() -> noExiste(id));
    }

    /** Como buscar, pero nadie más puede cambiar el producto hasta que termine la transacción. */
    @Transactional
    public Producto buscarParaModificar(Long id) {
        return repositorio.buscarConBloqueo(id).orElseThrow(() -> noExiste(id));
    }

    @Transactional
    public Producto crear(ProductoRequest datos) {
        if (repositorio.existsByCodigo(datos.codigo())) {
            throw new ConflictoException("Ya existe un producto con el código " + datos.codigo());
        }
        return repositorio.save(new Producto(
                datos.codigo(), datos.nombre(), datos.precio(), datos.stockMinimo()));
    }

    @Transactional
    public Producto actualizar(Long id, ProductoRequest datos) {
        Producto producto = buscarParaModificar(id);
        if (repositorio.existsByCodigoAndIdNot(datos.codigo(), id)) {
            throw new ConflictoException("Ya existe un producto con el código " + datos.codigo());
        }
        producto.actualizar(datos.codigo(), datos.nombre(), datos.precio(), datos.stockMinimo());
        return repositorio.save(producto);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarParaModificar(id);
        if (movimientos.existsByProductoId(id)) {
            throw new ConflictoException("No se puede eliminar: el producto tiene movimientos");
        }
        repositorio.delete(producto);
    }

    private NoEncontradoException noExiste(Long id) {
        return new NoEncontradoException("No existe el producto " + id);
    }
}
