package gt.com.chn.prestamos.application.usecase;

import gt.com.chn.prestamos.application.dto.Dtos.ClienteRequest;
import gt.com.chn.prestamos.application.dto.Dtos.ClienteResponse;
import gt.com.chn.prestamos.domain.exception.RecursoNoEncontradoException;
import gt.com.chn.prestamos.domain.exception.ReglaNegocioException;
import gt.com.chn.prestamos.domain.model.Cliente;
import gt.com.chn.prestamos.domain.repository.ClienteRepository;
import gt.com.chn.prestamos.domain.repository.SolicitudPrestamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class GestionClientesUseCase {

    private final ClienteRepository clienteRepository;
    private final SolicitudPrestamoRepository solicitudRepository;

    public GestionClientesUseCase(ClienteRepository clienteRepository,
                                   SolicitudPrestamoRepository solicitudRepository) {
        this.clienteRepository = clienteRepository;
        this.solicitudRepository = solicitudRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listarClientes() {
        return clienteRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtenerCliente(Long id) {
        return clienteRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", "id", id));
    }

    public ClienteResponse crearCliente(ClienteRequest request) {
        if (clienteRepository.existsByNumeroIdentificacion(request.numeroIdentificacion())) {
            throw new ReglaNegocioException("Ya existe un cliente con el número de identificación: " + request.numeroIdentificacion());
        }

        LocalDateTime ahora = LocalDateTime.now();
        Cliente cliente = new Cliente(
                null,
                request.nombre(),
                request.apellido(),
                request.numeroIdentificacion(),
                request.fechaNacimiento(),
                request.direccion(),
                request.correoElectronico(),
                request.telefono(),
                true,
                ahora,
                ahora
        );

        return toResponse(clienteRepository.save(cliente));
    }

    public ClienteResponse actualizarCliente(Long id, ClienteRequest request) {
        Cliente existente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", "id", id));

        clienteRepository.findByNumeroIdentificacion(request.numeroIdentificacion())
                .filter(c -> !c.id().equals(id))
                .ifPresent(c -> {
                    throw new ReglaNegocioException("El número de identificación ya está en uso por otro cliente.");
                });

        Cliente actualizado = new Cliente(
                existente.id(),
                request.nombre(),
                request.apellido(),
                request.numeroIdentificacion(),
                request.fechaNacimiento(),
                request.direccion(),
                request.correoElectronico(),
                request.telefono(),
                existente.activo(),
                existente.fechaCreacion(),
                LocalDateTime.now()
        );

        return toResponse(clienteRepository.save(actualizado));
    }

    public void eliminarCliente(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Cliente", "id", id);
        }
        solicitudRepository.deleteByClienteId(id);
        clienteRepository.deleteById(id);
    }

    private ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.id(),
                cliente.nombre(),
                cliente.apellido(),
                cliente.numeroIdentificacion(),
                cliente.fechaNacimiento(),
                cliente.direccion(),
                cliente.correoElectronico(),
                cliente.telefono(),
                cliente.activo(),
                cliente.fechaCreacion()
        );
    }
}
