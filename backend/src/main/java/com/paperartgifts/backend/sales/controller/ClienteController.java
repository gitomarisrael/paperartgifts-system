package com.paperartgifts.backend.sales.controller;

import com.paperartgifts.backend.audit.annotation.Auditable;
import com.paperartgifts.backend.sales.dto.ClienteRequest;
import com.paperartgifts.backend.sales.dto.ClienteResponse;
import com.paperartgifts.backend.sales.service.ClienteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Clientes", description = "Gestión del directorio de clientes")
@RestController
@RequestMapping("/clientes")
@PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // Lista todos los clientes o filtra por nombre con ?q=
    @GetMapping
    public List<ClienteResponse> listar(@RequestParam(required = false) String q) {
        if (q != null && !q.isBlank()) {
            return clienteService.buscarPorNombre(q);
        }
        return clienteService.listar();
    }

    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(@PathVariable Long id) {
        return clienteService.buscarPorId(id);
    }

    @PostMapping
    @Auditable(accion = "CREATE", entidad = "Cliente")
    public ResponseEntity<ClienteResponse> crear(@RequestBody @Valid ClienteRequest request) {
        return ResponseEntity.status(201).body(clienteService.crear(request));
    }
}
