package com.paperartgifts.backend.sales.repository;

import com.paperartgifts.backend.sales.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Buscar cliente por email para evitar duplicados al registrar
    Optional<Cliente> findByEmailIgnoreCase(String email);

    // Búsqueda parcial por nombre para el buscador del frontend
    List<Cliente> findByNombreContainingIgnoreCase(String nombre);
}
