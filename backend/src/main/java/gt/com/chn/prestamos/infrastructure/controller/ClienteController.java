package gt.com.chn.prestamos.infrastructure.controller;

import gt.com.chn.prestamos.application.dto.Dtos.*;
import gt.com.chn.prestamos.application.usecase.GestionClientesUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final GestionClientesUseCase gestionClientes;

    public ClienteController(GestionClientesUseCase gestionClientes) {
        this.gestionClientes = gestionClientes;
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listarClientes() {
        return ResponseEntity.ok(gestionClientes.listarClientes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> obtenerCliente(@PathVariable Long id) {
        return ResponseEntity.ok(gestionClientes.obtenerCliente(id));
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> crearCliente(@Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gestionClientes.crearCliente(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> actualizarCliente(@PathVariable Long id,
                                                              @Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.ok(gestionClientes.actualizarCliente(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCliente(@PathVariable Long id) {
        gestionClientes.eliminarCliente(id);
        return ResponseEntity.noContent().build();
    }
}
