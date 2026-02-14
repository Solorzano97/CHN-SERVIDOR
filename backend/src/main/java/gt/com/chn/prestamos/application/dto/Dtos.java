package gt.com.chn.prestamos.application.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class Dtos {

    private Dtos() {}

    // ======================== AUTH ========================

    public record LoginRequest(
        @NotBlank String correoElectronico,
        @NotBlank String contrasena
    ) {}

    public record RegisterRequest(
        @NotBlank @Email String correoElectronico,
        @NotBlank @Size(min = 6) String contrasena,
        @NotBlank String nombreCompleto,
        @NotBlank String rol
    ) {}

    public record AuthResponse(
        String token,
        String tipo,
        Long usuarioId,
        String nombreCompleto,
        String rol
    ) {}

    // ======================== CLIENTE ========================

    public record ClienteRequest(
        @NotBlank String nombre,
        @NotBlank String apellido,
        @NotBlank String numeroIdentificacion,
        @NotNull LocalDate fechaNacimiento,
        @NotBlank String direccion,
        @NotBlank @Email String correoElectronico,
        @NotBlank String telefono
    ) {}

    public record ClienteResponse(
        Long id,
        String nombre,
        String apellido,
        String numeroIdentificacion,
        LocalDate fechaNacimiento,
        String direccion,
        String correoElectronico,
        String telefono,
        boolean activo,
        LocalDateTime fechaCreacion
    ) {}

    // ======================== SOLICITUD ========================

    public record SolicitudPrestamoRequest(
        @NotNull Long clienteId,
        @NotNull @DecimalMin("1.00") BigDecimal montoSolicitado,
        @Min(1) @Max(360) int plazoMeses,
        @NotNull @DecimalMin("0.00") BigDecimal tasaInteresAnual,
        String proposito
    ) {}

    public record ResolucionSolicitudRequest(
        @NotBlank String estado,
        String motivoResolucion
    ) {}

    public record SolicitudPrestamoResponse(
        Long id,
        Long clienteId,
        String clienteNombreCompleto,
        BigDecimal montoSolicitado,
        int plazoMeses,
        BigDecimal tasaInteresAnual,
        String proposito,
        String estado,
        LocalDateTime fechaSolicitud,
        LocalDateTime fechaResolucion,
        String motivoResolucion
    ) {}

    // ======================== PRESTAMO ========================

    public record PrestamoResponse(
        Long id,
        Long solicitudId,
        Long clienteId,
        String clienteNombreCompleto,
        BigDecimal montoAprobado,
        BigDecimal tasaInteresAnual,
        int plazoMeses,
        BigDecimal cuotaMensual,
        BigDecimal saldoPendiente,
        BigDecimal totalPagado,
        String estado,
        LocalDateTime fechaAprobacion,
        LocalDate fechaVencimiento,
        List<PagoResponse> pagos
    ) {}

    // ======================== PAGO ========================

    public record PagoRequest(
        @NotNull Long prestamoId,
        @NotNull @DecimalMin("0.01") BigDecimal montoPago,
        String observaciones
    ) {}

    public record PagoResponse(
        Long id,
        Long prestamoId,
        BigDecimal montoPago,
        LocalDateTime fechaPago,
        String metodoPago,
        String numeroRecibo,
        String observaciones
    ) {}

    // ======================== ERROR ========================

    public record ErrorResponse(
        int status,
        String mensaje,
        LocalDateTime timestamp
    ) {}
}
