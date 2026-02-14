package gt.com.chn.prestamos.domain.repository;

import gt.com.chn.prestamos.domain.model.EstadoPrestamo;
import gt.com.chn.prestamos.domain.model.Prestamo;

import java.util.List;
import java.util.Optional;

public interface PrestamoRepository {

    List<Prestamo> findAll();

    List<Prestamo> findByClienteId(Long clienteId);

    List<Prestamo> findByEstado(EstadoPrestamo estado);

    Optional<Prestamo> findById(Long id);

    Optional<Prestamo> findBySolicitudId(Long solicitudId);

    Prestamo save(Prestamo prestamo);
}
