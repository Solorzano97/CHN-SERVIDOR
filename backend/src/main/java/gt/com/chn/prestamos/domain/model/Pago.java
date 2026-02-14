package gt.com.chn.prestamos.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Pago(
    Long id,
    Long prestamoId,
    BigDecimal montoPago,
    LocalDateTime fechaPago,
    String metodoPago,
    String numeroRecibo,
    Long registradoPorUsuarioId,
    String observaciones,
    LocalDateTime fechaCreacion
) {}
