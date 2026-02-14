package gt.com.chn.prestamos.infrastructure.controller;

import gt.com.chn.prestamos.application.dto.Dtos.*;
import gt.com.chn.prestamos.application.usecase.GestionPrestamosUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final GestionPrestamosUseCase gestionPrestamos;

    public PrestamoController(GestionPrestamosUseCase gestionPrestamos) {
        this.gestionPrestamos = gestionPrestamos;
    }

    @GetMapping
    public ResponseEntity<List<PrestamoResponse>> listarPrestamos() {
        return ResponseEntity.ok(gestionPrestamos.listarPrestamos());
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<PrestamoResponse>> listarPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(gestionPrestamos.listarPrestamosPorCliente(clienteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrestamoResponse> obtenerPrestamo(@PathVariable Long id) {
        return ResponseEntity.ok(gestionPrestamos.obtenerPrestamo(id));
    }

    @PostMapping("/pagos")
    public ResponseEntity<PagoResponse> registrarPago(@Valid @RequestBody PagoRequest request,
                                                       Authentication authentication) {
        Long usuarioId = (Long) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(gestionPrestamos.registrarPago(request, usuarioId));
    }
}
