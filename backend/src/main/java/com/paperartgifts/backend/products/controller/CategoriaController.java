package com.paperartgifts.backend.products.controller;

import com.paperartgifts.backend.products.model.Categoria;
import com.paperartgifts.backend.products.repository.CategoriaRepository;
import com.paperartgifts.backend.shared.logging.AppLogger;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Categorías", description = "Gestión del catálogo de categorías de productos")
@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private static final Logger log = LoggerFactory.getLogger(CategoriaController.class);

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // GET /categorias — lista todas las categorías (público, para el filtro del catálogo)
    @GetMapping
    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    // POST /categorias — solo ADMIN puede crear categorías nuevas
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Categoria> crear(@RequestBody @Valid CategoriaRequest request) {
        Categoria nueva = new Categoria();
        nueva.setNombre(request.nombre());
        nueva.setDescripcion(request.descripcion());
        Categoria guardada = categoriaRepository.save(nueva);
        AppLogger.ok(log, AppLogger.CATEGORIAS, AppLogger.CREATE,
                "categoría creada | id={} nombre={}", guardada.getId(), guardada.getNombre());
        return ResponseEntity.status(201).body(guardada);
    }

    record CategoriaRequest(
            @NotBlank(message = "El nombre es obligatorio") String nombre,
            String descripcion) {}
}
