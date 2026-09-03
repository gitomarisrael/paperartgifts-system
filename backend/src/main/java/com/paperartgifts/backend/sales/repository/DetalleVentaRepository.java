package com.paperartgifts.backend.sales.repository;

import com.paperartgifts.backend.sales.model.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    // Carga todos los detalles de una venta — para construir el recibo/PDF
    List<DetalleVenta> findByVentaId(Long ventaId);
}
