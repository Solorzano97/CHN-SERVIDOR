package gt.com.chn.prestamos.domain.repository;

import gt.com.chn.prestamos.domain.model.Pago;

import java.util.List;
import java.util.Optional;

public interface PagoRepository {

    List<Pago> findByPrestamoId(Long prestamoId);

    Optional<Pago> findById(Long id);

    Pago save(Pago pago);
}
