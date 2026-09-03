package com.paperartgifts.backend.sales.repository;

import com.paperartgifts.backend.sales.model.Venta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    // Filtro por rango de fechas — para reportes y consultas históricas
    Page<Venta> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    // Historial de ventas de un vendedor específico
    Page<Venta> findByUsuarioId(Long usuarioId, Pageable pageable);

    // Filtro por estado — ej: todas las ventas ANULADAS del mes
    Page<Venta> findByEstado(Venta.EstadoVenta estado, Pageable pageable);
}
