package gt.com.chn.prestamos.infrastructure.controller;

import gt.com.chn.prestamos.application.dto.Dtos.*;
import gt.com.chn.prestamos.application.usecase.GestionSolicitudesUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudPrestamoController {

    private final GestionSolicitudesUseCase gestionSolicitudes;

    public SolicitudPrestamoController(GestionSolicitudesUseCase gestionSolicitudes) {
        this.gestionSolicitudes = gestionSolicitudes;
    }

    @GetMapping
    public ResponseEntity<List<SolicitudPrestamoResponse>> listarSolicitudes() {
        return ResponseEntity.ok(gestionSolicitudes.listarSolicitudes());
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<SolicitudPrestamoResponse>> listarPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(gestionSolicitudes.listarSolicitudesPorCliente(clienteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudPrestamoResponse> obtenerSolicitud(@PathVariable Long id) {
        return ResponseEntity.ok(gestionSolicitudes.obtenerSolicitud(id));
    }

    @PostMapping
    public ResponseEntity<SolicitudPrestamoResponse> crearSolicitud(@Valid @RequestBody SolicitudPrestamoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gestionSolicitudes.crearSolicitud(request));
    }

    @PutMapping("/{id}/resolver")
    public ResponseEntity<SolicitudPrestamoResponse> resolverSolicitud(
            @PathVariable Long id,
            @Valid @RequestBody ResolucionSolicitudRequest request,
            Authentication authentication) {
        Long usuarioId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(gestionSolicitudes.resolverSolicitud(id, request, usuarioId));
    }
}
