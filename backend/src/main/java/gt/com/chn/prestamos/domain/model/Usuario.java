package gt.com.chn.prestamos.domain.model;

import java.time.LocalDateTime;

public record Usuario(
    Long id,
    String correoElectronico,
    String contrasenaHash,
    String nombreCompleto,
    Rol rol,
    boolean activo,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaActualizacion
) {}
