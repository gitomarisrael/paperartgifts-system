package com.paperartgifts.backend.products.dao.impl;

import com.paperartgifts.backend.products.dao.ProductoDAO;
import com.paperartgifts.backend.products.model.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// @Repository marca esta clase como componente de acceso a datos
// Spring la detecta automáticamente y la inyecta donde se necesite ProductoDAO
@Repository
public class ProductoDAOImpl implements ProductoDAO {

    // EntityManager es la puerta de entrada a JPA — permite construir y ejecutar queries
    // Spring lo inyecta automáticamente (es un bean gestionado por el contexto)
    private final EntityManager em;

    public ProductoDAOImpl(EntityManager em) {
        this.em = em;
    }

    // ---------------------------------------------------------------
    // buscarConFiltros — query dinámica con CriteriaBuilder
    // ---------------------------------------------------------------
    // CriteriaBuilder construye el WHERE en tiempo de ejecución agregando
    // solo las condiciones cuyos valores NO son null.
    // Es el equivalente a construir un String SQL con if/else, pero typesafe.
    @Override
    public Page<Producto> buscarConFiltros(Long categoriaId,
                                            BigDecimal precioMin,
                                            BigDecimal precioMax,
                                            String nombre,
                                            Pageable pageable) {

        CriteriaBuilder cb = em.getCriteriaBuilder();

        // ----- Query principal (trae los datos) -----
        CriteriaQuery<Producto> query = cb.createQuery(Producto.class);
        Root<Producto> p = query.from(Producto.class); // FROM productos p

        // Lista donde acumulamos las condiciones del WHERE
        List<Predicate> predicates = new ArrayList<>();

        // Solo mostramos productos activos siempre
        predicates.add(cb.isTrue(p.get("activo")));

        // Cada filtro se agrega solo si el valor no es null
        if (categoriaId != null) {
            predicates.add(cb.equal(p.get("categoria").get("id"), categoriaId));
        }
        if (precioMin != null) {
            predicates.add(cb.greaterThanOrEqualTo(p.get("precio"), precioMin));
        }
        if (precioMax != null) {
            predicates.add(cb.lessThanOrEqualTo(p.get("precio"), precioMax));
        }
        if (nombre != null && !nombre.isBlank()) {
            // LIKE '%nombre%' insensible a mayúsculas
            predicates.add(cb.like(cb.lower(p.get("nombre")),
                    "%" + nombre.toLowerCase() + "%"));
        }

        // Aplicar todos los predicates con AND
        query.where(predicates.toArray(new Predicate[0]));

        // Ejecutar con paginación: offset = página * tamaño, maxResults = tamaño de página
        TypedQuery<Producto> typedQuery = em.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());
        List<Producto> resultados = typedQuery.getResultList();

        // ----- Query de conteo (para calcular total de páginas) -----
        // Page<T> necesita saber cuántos registros hay en total, no solo en esta página
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Producto> pCount = countQuery.from(Producto.class);

        // Reutilizamos los mismos predicates pero los recreamos para el nuevo Root
        List<Predicate> countPredicates = new ArrayList<>();
        countPredicates.add(cb.isTrue(pCount.get("activo")));
        if (categoriaId != null)
            countPredicates.add(cb.equal(pCount.get("categoria").get("id"), categoriaId));
        if (precioMin != null)
            countPredicates.add(cb.greaterThanOrEqualTo(pCount.get("precio"), precioMin));
        if (precioMax != null)
            countPredicates.add(cb.lessThanOrEqualTo(pCount.get("precio"), precioMax));
        if (nombre != null && !nombre.isBlank())
            countPredicates.add(cb.like(cb.lower(pCount.get("nombre")),
                    "%" + nombre.toLowerCase() + "%"));

        countQuery.select(cb.count(pCount));
        countQuery.where(countPredicates.toArray(new Predicate[0]));
        Long total = em.createQuery(countQuery).getSingleResult();

        // PageImpl agrupa: lista de resultados + info de paginación + total
        return new PageImpl<>(resultados, pageable, total);
    }

    // ---------------------------------------------------------------
    // listarConStockBajo — JPQL simple con parámetro
    // ---------------------------------------------------------------
    // JPQL usa nombres de clases y campos Java (no nombres de tabla/columna SQL)
    // Producto (clase Java) → tabla productos, p.stock → columna stock
    @Override
    public List<Producto> listarConStockBajo(int umbral) {
        return em.createQuery(
                "SELECT p FROM Producto p " +
                "WHERE p.stock < :umbral AND p.activo = true " +
                "ORDER BY p.stock ASC",
                Producto.class)
                .setParameter("umbral", umbral)
                .getResultList();
    }
}
