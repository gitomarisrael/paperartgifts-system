package com.paperartgifts.backend.sales.service;

import com.paperartgifts.backend.sales.dto.ClienteRequest;
import com.paperartgifts.backend.sales.dto.ClienteResponse;
import com.paperartgifts.backend.sales.model.Cliente;
import com.paperartgifts.backend.sales.repository.ClienteRepository;
import com.paperartgifts.backend.shared.logging.AppLogger;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private static final Logger log = LoggerFactory.getLogger(ClienteService.class);

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream().map(ClienteResponse::from).toList();
    }

    public List<ClienteResponse> buscarPorNombre(String nombre) {
        return clienteRepository.findByNombreContainingIgnoreCase(nombre)
                .stream().map(ClienteResponse::from).toList();
    }

    public ClienteResponse buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .map(ClienteResponse::from)
                .orElseThrow(() -> {
                    AppLogger.fail(log, AppLogger.CLIENTES, AppLogger.DETAIL,
                            "cliente no encontrado | id={}", id);
                    return new EntityNotFoundException("Cliente no encontrado");
                });
    }

    public ClienteResponse crear(ClienteRequest request) {
        Cliente cliente = new Cliente();
        cliente.setNombre(request.getNombre());
        cliente.setEmail(request.getEmail());
        cliente.setTelefono(request.getTelefono());
        if (request.getTipoCliente() != null) {
            cliente.setTipoCliente(request.getTipoCliente());
        }

        ClienteResponse respuesta = ClienteResponse.from(clienteRepository.save(cliente));
        AppLogger.ok(log, AppLogger.CLIENTES, AppLogger.CREATE,
                "cliente registrado | id={} nombre={}", respuesta.getId(), respuesta.getNombre());
        return respuesta;
    }
}
