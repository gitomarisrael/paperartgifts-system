package com.paperartgifts.backend.products.dao;

import com.paperartgifts.backend.products.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

// DAO (Data Access Object) — define consultas complejas que Spring Data no puede
// generar automáticamente a partir del nombre del método.
// Esta interfaz es el CONTRATO: dice QUÉ se puede hacer, no CÓMO.
// El CÓMO lo implementa ProductoDAOImpl con JPQL y EntityManager.
public interface ProductoDAO {

    // Búsqueda con múltiples filtros opcionales combinados.
    // Ningún Repository de Spring Data puede generar esto automáticamente
    // porque los filtros son opcionales — si categoriaId es null, no filtra por categoría.
    Page<Producto> buscarConFiltros(Long categoriaId,
                                    BigDecimal precioMin,
                                    BigDecimal precioMax,
                                    String nombre,
                                    Pageable pageable);

    // Lista productos cuyo stock está por debajo del umbral dado.
    // Se usa en el dashboard para mostrar alertas de stock bajo.
    List<Producto> listarConStockBajo(int umbral);
}
