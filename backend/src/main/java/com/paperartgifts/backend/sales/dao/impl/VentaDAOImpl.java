package com.paperartgifts.backend.sales.dao.impl;

import com.paperartgifts.backend.sales.dao.VentaDAO;
import com.paperartgifts.backend.sales.dao.dto.ProductoMasVendidoDTO;
import com.paperartgifts.backend.sales.dao.dto.ReporteDiarioDTO;
import com.paperartgifts.backend.sales.dao.dto.VentaResumenDTO;
import com.paperartgifts.backend.sales.model.Venta;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class VentaDAOImpl implements VentaDAO {

    private final EntityManager em;

    public VentaDAOImpl(EntityManager em) {
        this.em = em;
    }

    // ---------------------------------------------------------------
    // REPORTE DIARIO
    // ---------------------------------------------------------------
    // Agrega todas las ventas COMPLETADAS del día actual.
    // COALESCE evita null si no hay ventas — devuelve 0 en vez de null.
    @Override
    public ReporteDiarioDTO obtenerReporteDiario() {

        LocalDateTime inicioHoy = LocalDate.now().atStartOfDay();
        LocalDateTime finHoy    = inicioHoy.plusDays(1);

        Object[] resultado = (Object[]) em.createQuery("""
                SELECT COUNT(v), COALESCE(SUM(v.total), 0), COALESCE(AVG(v.total), 0)
                FROM Venta v
                WHERE v.estado = :estado
                  AND v.fecha >= :inicio
                  AND v.fecha < :fin
                """)
                .setParameter("estado", Venta.EstadoVenta.COMPLETADA)
                .setParameter("inicio", inicioHoy)
                .setParameter("fin", finHoy)
                .getSingleResult();

        // SUM y AVG en JPQL pueden devolver Double o BigDecimal según el driver — convertimos via Number
        Long cantidad       = (Long) resultado[0];
        BigDecimal total    = new BigDecimal(resultado[1].toString());
        BigDecimal promedio = new BigDecimal(resultado[2].toString());

        return new ReporteDiarioDTO(LocalDate.now(), cantidad, total, promedio);
    }

    // ---------------------------------------------------------------
    // PRODUCTOS MÁS VENDIDOS
    // ---------------------------------------------------------------
    // GROUP BY producto para sumar unidades vendidas y dinero generado.
    // Solo ventas COMPLETADAS — las ANULADAS no cuentan.
    @Override
    public List<ProductoMasVendidoDTO> obtenerProductosMasVendidos(int limit) {

        return em.createQuery("""
                SELECT new com.paperartgifts.backend.sales.dao.dto.ProductoMasVendidoDTO(
                    d.producto.id,
                    d.producto.nombre,
                    SUM(d.cantidad),
                    SUM(d.subtotal)
                )
                FROM DetalleVenta d
                WHERE d.venta.estado = :estado
                GROUP BY d.producto.id, d.producto.nombre
                ORDER BY SUM(d.cantidad) DESC
                """, ProductoMasVendidoDTO.class)
                .setParameter("estado", Venta.EstadoVenta.COMPLETADA)
                .setMaxResults(limit)
                .getResultList();
    }

    // ---------------------------------------------------------------
    // VENTAS POR PERIODO
    // ---------------------------------------------------------------
    // Devuelve resúmenes (sin detalles) para no sobrecargar la respuesta.
    // clienteNombre puede ser null — la venta puede no tener cliente registrado.
    @Override
    public List<VentaResumenDTO> obtenerVentasPorPeriodo(LocalDate inicio, LocalDate fin) {

        return em.createQuery("""
                SELECT new com.paperartgifts.backend.sales.dao.dto.VentaResumenDTO(
                    v.id,
                    v.fecha,
                    v.total,
                    v.estado,
                    v.cliente.nombre,
                    v.usuario.nombre
                )
                FROM Venta v
                WHERE v.fecha >= :inicio AND v.fecha < :fin
                ORDER BY v.fecha DESC
                """, VentaResumenDTO.class)
                .setParameter("inicio", inicio.atStartOfDay())
                .setParameter("fin", fin.plusDays(1).atStartOfDay())
                .getResultList();
    }
}
