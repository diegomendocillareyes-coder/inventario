package com.inventario.producto;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/** Spring escribe el SQL: save, findAll, findById, delete... y también estos, por su nombre. */
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    // Bloquea la fila hasta terminar: si dos personas retiran a la vez, la segunda espera
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> buscarConBloqueo(Long id);

    @Query("select p from Producto p where p.stock < p.stockMinimo order by p.nombre")
    List<Producto> buscarPorReponer();
}
