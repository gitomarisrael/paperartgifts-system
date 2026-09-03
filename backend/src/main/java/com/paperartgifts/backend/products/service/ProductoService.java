package com.paperartgifts.backend.products.service;

import com.paperartgifts.backend.products.dao.ProductoDAO;
import com.paperartgifts.backend.products.dto.ProductoRequest;
import com.paperartgifts.backend.products.dto.ProductoResponse;
import com.paperartgifts.backend.products.model.Categoria;
import com.paperartgifts.backend.products.model.Producto;
import com.paperartgifts.backend.products.repository.CategoriaRepository;
import com.paperartgifts.backend.products.repository.ProductoRepository;
import com.paperartgifts.backend.shared.CloudinaryService;
import com.paperartgifts.backend.shared.logging.AppLogger;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductoService {

    private static final Logger log = LoggerFactory.getLogger(ProductoService.class);

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoDAO productoDAO;
    private final CloudinaryService cloudinaryService;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository,
                           ProductoDAO productoDAO,
                           CloudinaryService cloudinaryService) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoDAO = productoDAO;
        this.cloudinaryService = cloudinaryService;
    }

    // ---------------------------------------------------------------
    // CONSULTAS
    // ---------------------------------------------------------------

    public Page<ProductoResponse> listar(Long categoriaId, BigDecimal precioMin,
                                          BigDecimal precioMax, Pageable pageable) {
        Page<ProductoResponse> resultado = productoDAO
                .buscarConFiltros(categoriaId, precioMin, precioMax, null, pageable)
                .map(ProductoResponse::from);
        AppLogger.debug(log, AppLogger.PRODUCTOS, AppLogger.LIST,
                "catálogo consultado | total={} page={}", resultado.getTotalElements(), pageable.getPageNumber());
        return resultado;
    }

    public Page<ProductoResponse> buscarPorNombre(String nombre, Pageable pageable) {
        Page<ProductoResponse> resultado = productoRepository
                .findByNombreContainingIgnoreCaseAndActivoTrue(nombre, pageable)
                .map(ProductoResponse::from);
        AppLogger.debug(log, AppLogger.PRODUCTOS, AppLogger.LIST,
                "búsqueda por nombre | q={} total={}", nombre, resultado.getTotalElements());
        return resultado;
    }

    public ProductoResponse buscarPorId(Long id) {
        return productoRepository.findById(id)
                .map(ProductoResponse::from)
                .orElseThrow(() -> {
                    AppLogger.fail(log, AppLogger.PRODUCTOS, AppLogger.DETAIL,
                            "producto no encontrado | id={}", id);
                    return new EntityNotFoundException("Producto no encontrado");
                });
    }

    public List<ProductoResponse> listarConStockBajo(int umbral) {
        List<ProductoResponse> resultado = productoDAO.listarConStockBajo(umbral)
                .stream().map(ProductoResponse::from).toList();
        AppLogger.debug(log, AppLogger.PRODUCTOS, AppLogger.LIST,
                "stock bajo consultado | umbral={} cantidad={}", umbral, resultado.size());
        return resultado;
    }

    // ---------------------------------------------------------------
    // CREAR
    // ---------------------------------------------------------------

    @Transactional
    public ProductoResponse crear(ProductoRequest request, MultipartFile imagen) throws IOException {
        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada"));

        Producto producto = new Producto();
        producto.setNombre(request.getNombre());
        producto.setCategoria(categoria);
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());

        if (imagen != null && !imagen.isEmpty()) {
            producto.setImagenUrl(cloudinaryService.uploadImage(imagen));
        }

        ProductoResponse respuesta = ProductoResponse.from(productoRepository.save(producto));
        AppLogger.ok(log, AppLogger.PRODUCTOS, AppLogger.CREATE,
                "producto creado | id={} nombre={} categoria={}",
                respuesta.getId(), respuesta.getNombre(), respuesta.getCategoriaNombre());
        return respuesta;
    }

    // ---------------------------------------------------------------
    // EDITAR
    // ---------------------------------------------------------------

    @Transactional
    public ProductoResponse editar(Long id, ProductoRequest request, MultipartFile imagen) throws IOException {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada"));

        producto.setNombre(request.getNombre());
        producto.setCategoria(categoria);
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());

        if (imagen != null && !imagen.isEmpty()) {
            producto.setImagenUrl(cloudinaryService.uploadImage(imagen));
        }

        ProductoResponse respuesta = ProductoResponse.from(productoRepository.save(producto));
        AppLogger.ok(log, AppLogger.PRODUCTOS, AppLogger.UPDATE,
                "producto editado | id={} nombre={}", respuesta.getId(), respuesta.getNombre());
        return respuesta;
    }

    // ---------------------------------------------------------------
    // AJUSTAR STOCK
    // ---------------------------------------------------------------

    @Transactional
    public ProductoResponse ajustarStock(Long id, int cantidad) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        int nuevoStock = producto.getStock() + cantidad;
        if (nuevoStock < 0) {
            AppLogger.fail(log, AppLogger.PRODUCTOS, AppLogger.STOCK,
                    "stock insuficiente | id={} actual={} solicitado={}",
                    id, producto.getStock(), cantidad);
            throw new IllegalArgumentException("Stock insuficiente");
        }

        producto.setStock(nuevoStock);
        ProductoResponse respuesta = ProductoResponse.from(productoRepository.save(producto));
        AppLogger.ok(log, AppLogger.PRODUCTOS, AppLogger.STOCK,
                "stock ajustado | id={} delta={} nuevoStock={}", id, cantidad, nuevoStock);
        return respuesta;
    }

    // ---------------------------------------------------------------
    // SOFT DELETE
    // ---------------------------------------------------------------

    @Transactional
    public void darDeBaja(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));
        producto.setActivo(false);
        productoRepository.save(producto);
        AppLogger.ok(log, AppLogger.PRODUCTOS, AppLogger.DELETE,
                "producto dado de baja | id={} nombre={}", id, producto.getNombre());
    }
}
