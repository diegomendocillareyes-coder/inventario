package com.inventario.movimiento;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByProductoIdOrderByIdDesc(Long productoId);

    boolean existsByProductoId(Long productoId);
}
