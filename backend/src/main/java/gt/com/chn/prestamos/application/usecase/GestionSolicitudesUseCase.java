package gt.com.chn.prestamos.application.usecase;

import gt.com.chn.prestamos.application.dto.Dtos.*;
import gt.com.chn.prestamos.domain.exception.RecursoNoEncontradoException;
import gt.com.chn.prestamos.domain.exception.ReglaNegocioException;
import gt.com.chn.prestamos.domain.model.*;
import gt.com.chn.prestamos.domain.repository.ClienteRepository;
import gt.com.chn.prestamos.domain.repository.PrestamoRepository;
import gt.com.chn.prestamos.domain.repository.SolicitudPrestamoRepository;
import gt.com.chn.prestamos.domain.service.CalculadoraPrestamo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class GestionSolicitudesUseCase {

    private final SolicitudPrestamoRepository solicitudRepository;
    private final ClienteRepository clienteRepository;
    private final PrestamoRepository prestamoRepository;

    public GestionSolicitudesUseCase(SolicitudPrestamoRepository solicitudRepository,
                                      ClienteRepository clienteRepository,
                                      PrestamoRepository prestamoRepository) {
        this.solicitudRepository = solicitudRepository;
        this.clienteRepository = clienteRepository;
        this.prestamoRepository = prestamoRepository;
    }

    @Transactional(readOnly = true)
    public List<SolicitudPrestamoResponse> listarSolicitudes() {
        return solicitudRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitudPrestamoResponse> listarSolicitudesPorCliente(Long clienteId) {
        return solicitudRepository.findByClienteId(clienteId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SolicitudPrestamoResponse obtenerSolicitud(Long id) {
        return solicitudRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud", "id", id));
    }

    public SolicitudPrestamoResponse crearSolicitud(SolicitudPrestamoRequest request) {
        if (!clienteRepository.existsById(request.clienteId())) {
            throw new RecursoNoEncontradoException("Cliente", "id", request.clienteId());
        }

        LocalDateTime ahora = LocalDateTime.now();
        SolicitudPrestamo solicitud = new SolicitudPrestamo(
                null,
                request.clienteId(),
                request.montoSolicitado(),
                request.plazoMeses(),
                request.tasaInteresAnual(),
                request.proposito(),
                EstadoSolicitud.EN_PROCESO,
                ahora,
                null,
                null,
                null,
                ahora,
                ahora
        );

        return toResponse(solicitudRepository.save(solicitud));
    }

    public SolicitudPrestamoResponse resolverSolicitud(Long solicitudId, ResolucionSolicitudRequest request, Long usuarioId) {
        SolicitudPrestamo solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud", "id", solicitudId));

        if (solicitud.estado() != EstadoSolicitud.EN_PROCESO) {
            throw new ReglaNegocioException("Solo se pueden resolver solicitudes en estado EN_PROCESO.");
        }

        EstadoSolicitud nuevoEstado = EstadoSolicitud.valueOf(request.estado().toUpperCase());
        if (nuevoEstado == EstadoSolicitud.EN_PROCESO) {
            throw new ReglaNegocioException("El estado de resolución debe ser APROBADO o RECHAZADO.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        SolicitudPrestamo resuelta = new SolicitudPrestamo(
                solicitud.id(),
                solicitud.clienteId(),
                solicitud.montoSolicitado(),
                solicitud.plazoMeses(),
                solicitud.tasaInteresAnual(),
                solicitud.proposito(),
                nuevoEstado,
                solicitud.fechaSolicitud(),
                ahora,
                usuarioId,
                request.motivoResolucion(),
                solicitud.fechaCreacion(),
                ahora
        );

        SolicitudPrestamo guardada = solicitudRepository.save(resuelta);

        if (nuevoEstado == EstadoSolicitud.APROBADO) {
            crearPrestamoDesdeAprobacion(guardada);
        }

        return toResponse(guardada);
    }

    private void crearPrestamoDesdeAprobacion(SolicitudPrestamo solicitud) {
        BigDecimal cuotaMensual = CalculadoraPrestamo.calcularCuotaMensual(
                solicitud.montoSolicitado(),
                solicitud.tasaInteresAnual(),
                solicitud.plazoMeses()
        );

        LocalDateTime ahora = LocalDateTime.now();
        Prestamo prestamo = new Prestamo(
                null,
                solicitud.id(),
                solicitud.clienteId(),
                solicitud.montoSolicitado(),
                solicitud.tasaInteresAnual(),
                solicitud.plazoMeses(),
                cuotaMensual,
                solicitud.montoSolicitado(),
                BigDecimal.ZERO,
                EstadoPrestamo.ACTIVO,
                ahora,
                LocalDate.now().plusMonths(solicitud.plazoMeses()),
                ahora,
                ahora
        );

        prestamoRepository.save(prestamo);
    }

    private SolicitudPrestamoResponse toResponse(SolicitudPrestamo solicitud) {
        String clienteNombre = clienteRepository.findById(solicitud.clienteId())
                .map(Cliente::nombreCompleto)
                .orElse("Desconocido");

        return new SolicitudPrestamoResponse(
                solicitud.id(),
                solicitud.clienteId(),
                clienteNombre,
                solicitud.montoSolicitado(),
                solicitud.plazoMeses(),
                solicitud.tasaInteresAnual(),
                solicitud.proposito(),
                solicitud.estado().name(),
                solicitud.fechaSolicitud(),
                solicitud.fechaResolucion(),
                solicitud.motivoResolucion()
        );
    }
}
