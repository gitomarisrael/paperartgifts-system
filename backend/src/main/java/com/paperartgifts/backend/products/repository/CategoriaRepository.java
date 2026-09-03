package com.paperartgifts.backend.products.repository;

import com.paperartgifts.backend.products.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository ya incluye: findAll, findById, save, deleteById, count, etc.
// No necesitamos métodos extra por ahora — el CRUD básico es suficiente para categorías
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
