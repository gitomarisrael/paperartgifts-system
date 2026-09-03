package com.paperartgifts.backend.products.repository;

import com.paperartgifts.backend.products.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// Page<Producto> = resultado paginado que incluye: lista de productos, total de páginas,
// total de elementos, número de página actual — listo para el frontend sin cálculos extras
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // SELECT * FROM productos WHERE activo = true  (con paginación)
    // Usado en el catálogo principal — oculta los productos dados de baja
    Page<Producto> findByActivoTrue(Pageable pageable);

    // SELECT * FROM productos WHERE categoria_id = ? (con paginación)
    // Usado para filtrar el catálogo por categoría
    Page<Producto> findByCategoriaId(Long categoriaId, Pageable pageable);

    // SELECT * FROM productos WHERE LOWER(nombre) LIKE LOWER('%?%') AND activo = true
    // Spring Data traduce "ContainingIgnoreCase" a un LIKE insensible a mayúsculas
    // Usado en la barra de búsqueda del frontend
    Page<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre, Pageable pageable);
}
