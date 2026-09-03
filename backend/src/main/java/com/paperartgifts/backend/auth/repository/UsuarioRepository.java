package com.paperartgifts.backend.auth.repository;

import com.paperartgifts.backend.auth.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// JpaRepository<Usuario, Long> nos da gratis: save, findById, findAll, delete, count, etc.
// El segundo genérico (Long) es el tipo del campo @Id de la entidad
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Spring Data genera el SQL automáticamente a partir del nombre del método:
    // "findBy" + "Email" → SELECT * FROM usuarios WHERE email = ?
    // Optional porque el email puede no existir — el caller decide qué hacer si está vacío
    Optional<Usuario> findByEmail(String email);
}
