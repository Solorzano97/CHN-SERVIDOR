package gt.com.chn.prestamos.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SolicitudPrestamo(
    Long id,
    Long clienteId,
    BigDecimal montoSolicitado,
    int plazoMeses,
    BigDecimal tasaInteresAnual,
    String proposito,
    EstadoSolicitud estado,
    LocalDateTime fechaSolicitud,
    LocalDateTime fechaResolucion,
    Long resueltoPorUsuarioId,
    String motivoResolucion,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaActualizacion
) {}
