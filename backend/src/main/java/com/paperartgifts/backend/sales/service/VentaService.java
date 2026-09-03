package com.paperartgifts.backend.sales.service;

import com.paperartgifts.backend.auth.model.Usuario;
import com.paperartgifts.backend.auth.repository.UsuarioRepository;
import com.paperartgifts.backend.products.model.Producto;
import com.paperartgifts.backend.products.repository.ProductoRepository;
import com.paperartgifts.backend.sales.dao.VentaDAO;
import com.paperartgifts.backend.sales.dao.dto.ProductoMasVendidoDTO;
import com.paperartgifts.backend.sales.dao.dto.ReporteDiarioDTO;
import com.paperartgifts.backend.sales.dao.dto.VentaResumenDTO;
import com.paperartgifts.backend.sales.dto.DetalleVentaRequest;
import com.paperartgifts.backend.sales.dto.VentaRequest;
import com.paperartgifts.backend.sales.dto.VentaResponse;
import com.paperartgifts.backend.sales.model.Cliente;
import com.paperartgifts.backend.sales.model.DetalleVenta;
import com.paperartgifts.backend.sales.model.Venta;
import com.paperartgifts.backend.sales.repository.ClienteRepository;
import com.paperartgifts.backend.sales.repository.VentaRepository;
import com.paperartgifts.backend.shared.logging.AppLogger;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class VentaService {

    private static final Logger log = LoggerFactory.getLogger(VentaService.class);

    private final VentaRepository ventaRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final VentaDAO ventaDAO;

    public VentaService(VentaRepository ventaRepository,
                        ClienteRepository clienteRepository,
                        ProductoRepository productoRepository,
                        UsuarioRepository usuarioRepository,
                        VentaDAO ventaDAO) {
        this.ventaRepository   = ventaRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository  = usuarioRepository;
        this.ventaDAO           = ventaDAO;
    }

    // ---------------------------------------------------------------
    // CREAR VENTA
    // ---------------------------------------------------------------
    // @Transactional garantiza que si algo falla a mitad (ej: stock insuficiente en el
    // producto 3 de 5), TODO el método se revierte — ningún stock queda decrementado.
    @Transactional
    public VentaResponse crearVenta(VentaRequest request, Long usuarioId) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        // Paso 1: validar stock de TODOS los productos antes de tocar nada
        // Si falla aquí, el rollback es gratuito porque no hemos modificado nada aún
        for (DetalleVentaRequest detalle : request.getDetalles()) {
            Producto producto = productoRepository.findById(detalle.getProductoId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Producto no encontrado: id=" + detalle.getProductoId()));

            if (!producto.getActivo()) {
                throw new IllegalArgumentException(
                        "Producto inactivo: " + producto.getNombre());
            }

            if (producto.getStock() < detalle.getCantidad()) {
                AppLogger.fail(log, AppLogger.VENTAS, AppLogger.CREATE,
                        "stock insuficiente | productoId={} solicitado={} disponible={}",
                        producto.getId(), detalle.getCantidad(), producto.getStock());
                throw new IllegalArgumentException(
                        "Stock insuficiente para: " + producto.getNombre()
                        + " (disponible: " + producto.getStock() + ")");
            }
        }

        // Paso 2: construir la cabecera de la venta
        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setNotas(request.getNotas());

        if (request.getClienteId() != null) {
            Cliente cliente = clienteRepository.findById(request.getClienteId())
                    .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado"));
            venta.setCliente(cliente);
        }

        // Paso 3: construir los detalles, decrementar stock y calcular total
        List<DetalleVenta> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVentaRequest dr : request.getDetalles()) {
            Producto producto = productoRepository.findById(dr.getProductoId()).orElseThrow();

            BigDecimal subtotal = producto.getPrecio()
                    .multiply(BigDecimal.valueOf(dr.getCantidad()));

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(dr.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(subtotal);

            detalles.add(detalle);
            total = total.add(subtotal);

            // Decrementar stock — si la transacción falla después, esto se revierte
            producto.setStock(producto.getStock() - dr.getCantidad());
            productoRepository.save(producto);
        }

        venta.setDetalles(detalles);
        venta.setTotal(total);

        VentaResponse respuesta = VentaResponse.from(ventaRepository.save(venta));
        AppLogger.ok(log, AppLogger.VENTAS, AppLogger.CREATE,
                "venta creada | id={} total={} items={} usuarioId={}",
                respuesta.getId(), total, detalles.size(), usuarioId);
        return respuesta;
    }

    // ---------------------------------------------------------------
    // CONSULTAS
    // ---------------------------------------------------------------

    public VentaResponse buscarPorId(Long id) {
        return ventaRepository.findById(id)
                .map(VentaResponse::from)
                .orElseThrow(() -> {
                    AppLogger.fail(log, AppLogger.VENTAS, AppLogger.DETAIL,
                            "venta no encontrada | id={}", id);
                    return new EntityNotFoundException("Venta no encontrada");
                });
    }

    public Page<VentaResponse> listar(Pageable pageable) {
        return ventaRepository.findAll(pageable).map(VentaResponse::from);
    }

    // ---------------------------------------------------------------
    // REPORTES (delegan al DAO)
    // ---------------------------------------------------------------

    public ReporteDiarioDTO reporteDiario() {
        ReporteDiarioDTO reporte = ventaDAO.obtenerReporteDiario();
        AppLogger.debug(log, AppLogger.VENTAS, AppLogger.LIST,
                "reporte diario consultado | fecha={} ventas={}", reporte.getFecha(), reporte.getCantidadVentas());
        return reporte;
    }

    public List<ProductoMasVendidoDTO> productosMasVendidos(int limit) {
        return ventaDAO.obtenerProductosMasVendidos(limit);
    }

    public List<VentaResumenDTO> ventasPorPeriodo(LocalDate inicio, LocalDate fin) {
        return ventaDAO.obtenerVentasPorPeriodo(inicio, fin);
    }
}
