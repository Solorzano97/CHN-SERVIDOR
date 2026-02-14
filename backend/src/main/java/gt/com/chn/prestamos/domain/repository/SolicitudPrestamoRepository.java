package gt.com.chn.prestamos.domain.repository;

import gt.com.chn.prestamos.domain.model.EstadoSolicitud;
import gt.com.chn.prestamos.domain.model.SolicitudPrestamo;

import java.util.List;
import java.util.Optional;

public interface SolicitudPrestamoRepository {

    List<SolicitudPrestamo> findAll();

    List<SolicitudPrestamo> findByClienteId(Long clienteId);

    List<SolicitudPrestamo> findByEstado(EstadoSolicitud estado);

    Optional<SolicitudPrestamo> findById(Long id);

    SolicitudPrestamo save(SolicitudPrestamo solicitud);

    void deleteByClienteId(Long clienteId);
}
