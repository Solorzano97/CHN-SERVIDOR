package gt.com.chn.prestamos.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Prestamo(
    Long id,
    Long solicitudId,
    Long clienteId,
    BigDecimal montoAprobado,
    BigDecimal tasaInteresAnual,
    int plazoMeses,
    BigDecimal cuotaMensual,
    BigDecimal saldoPendiente,
    BigDecimal totalPagado,
    EstadoPrestamo estado,
    LocalDateTime fechaAprobacion,
    LocalDate fechaVencimiento,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaActualizacion
) {}
