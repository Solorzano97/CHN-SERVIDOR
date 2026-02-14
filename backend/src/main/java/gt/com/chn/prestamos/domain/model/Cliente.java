package gt.com.chn.prestamos.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Cliente(
    Long id,
    String nombre,
    String apellido,
    String numeroIdentificacion,
    LocalDate fechaNacimiento,
    String direccion,
    String correoElectronico,
    String telefono,
    boolean activo,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaActualizacion
) {
    public String nombreCompleto() {
        return nombre + " " + apellido;
    }
}
