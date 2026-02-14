package gt.com.chn.prestamos.application.usecase;

import gt.com.chn.prestamos.application.dto.Dtos.*;
import gt.com.chn.prestamos.domain.exception.RecursoNoEncontradoException;
import gt.com.chn.prestamos.domain.exception.ReglaNegocioException;
import gt.com.chn.prestamos.domain.model.*;
import gt.com.chn.prestamos.domain.repository.ClienteRepository;
import gt.com.chn.prestamos.domain.repository.PagoRepository;
import gt.com.chn.prestamos.domain.repository.PrestamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Transactional
public class GestionPrestamosUseCase {

    private final PrestamoRepository prestamoRepository;
    private final PagoRepository pagoRepository;
    private final ClienteRepository clienteRepository;
    private final AtomicLong reciboSequence = new AtomicLong(1);

    public GestionPrestamosUseCase(PrestamoRepository prestamoRepository,
                                    PagoRepository pagoRepository,
                                    ClienteRepository clienteRepository) {
        this.prestamoRepository = prestamoRepository;
        this.pagoRepository = pagoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<PrestamoResponse> listarPrestamos() {
        return prestamoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PrestamoResponse> listarPrestamosPorCliente(Long clienteId) {
        return prestamoRepository.findByClienteId(clienteId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PrestamoResponse obtenerPrestamo(Long id) {
        return prestamoRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("Préstamo", "id", id));
    }

    public PagoResponse registrarPago(PagoRequest request, Long usuarioId) {
        Prestamo prestamo = prestamoRepository.findById(request.prestamoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Préstamo", "id", request.prestamoId()));

        if (prestamo.estado() != EstadoPrestamo.ACTIVO) {
            throw new ReglaNegocioException("Solo se pueden registrar pagos en préstamos activos.");
        }

        if (request.montoPago().compareTo(prestamo.saldoPendiente()) > 0) {
            throw new ReglaNegocioException("El monto del pago (Q" + request.montoPago() +
                    ") excede el saldo pendiente (Q" + prestamo.saldoPendiente() + ").");
        }

        String numeroRecibo = generarNumeroRecibo();

        Pago pago = new Pago(
                null,
                request.prestamoId(),
                request.montoPago(),
                LocalDateTime.now(),
                "EFECTIVO",
                numeroRecibo,
                usuarioId,
                request.observaciones(),
                LocalDateTime.now()
        );

        Pago pagoGuardado = pagoRepository.save(pago);

        BigDecimal nuevoSaldo = prestamo.saldoPendiente().subtract(request.montoPago());
        BigDecimal nuevoTotalPagado = prestamo.totalPagado().add(request.montoPago());
        EstadoPrestamo nuevoEstado = nuevoSaldo.compareTo(BigDecimal.ZERO) == 0
                ? EstadoPrestamo.PAGADO
                : EstadoPrestamo.ACTIVO;

        Prestamo prestamoActualizado = new Prestamo(
                prestamo.id(),
                prestamo.solicitudId(),
                prestamo.clienteId(),
                prestamo.montoAprobado(),
                prestamo.tasaInteresAnual(),
                prestamo.plazoMeses(),
                prestamo.cuotaMensual(),
                nuevoSaldo,
                nuevoTotalPagado,
                nuevoEstado,
                prestamo.fechaAprobacion(),
                prestamo.fechaVencimiento(),
                prestamo.fechaCreacion(),
                LocalDateTime.now()
        );

        prestamoRepository.save(prestamoActualizado);

        return toPagoResponse(pagoGuardado);
    }

    private String generarNumeroRecibo() {
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "REC-" + fecha + "-" + String.format("%06d", reciboSequence.getAndIncrement());
    }

    private PrestamoResponse toResponse(Prestamo prestamo) {
        String clienteNombre = clienteRepository.findById(prestamo.clienteId())
                .map(Cliente::nombreCompleto)
                .orElse("Desconocido");

        List<PagoResponse> pagos = pagoRepository.findByPrestamoId(prestamo.id()).stream()
                .map(this::toPagoResponse)
                .toList();

        return new PrestamoResponse(
                prestamo.id(),
                prestamo.solicitudId(),
                prestamo.clienteId(),
                clienteNombre,
                prestamo.montoAprobado(),
                prestamo.tasaInteresAnual(),
                prestamo.plazoMeses(),
                prestamo.cuotaMensual(),
                prestamo.saldoPendiente(),
                prestamo.totalPagado(),
                prestamo.estado().name(),
                prestamo.fechaAprobacion(),
                prestamo.fechaVencimiento(),
                pagos
        );
    }

    private PagoResponse toPagoResponse(Pago pago) {
        return new PagoResponse(
                pago.id(),
                pago.prestamoId(),
                pago.montoPago(),
                pago.fechaPago(),
                pago.metodoPago(),
                pago.numeroRecibo(),
                pago.observaciones()
        );
    }
}
