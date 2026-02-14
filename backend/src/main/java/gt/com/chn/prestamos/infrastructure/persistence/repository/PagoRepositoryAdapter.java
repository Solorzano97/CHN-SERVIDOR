package gt.com.chn.prestamos.infrastructure.persistence.repository;

import gt.com.chn.prestamos.domain.model.Pago;
import gt.com.chn.prestamos.domain.repository.PagoRepository;
import gt.com.chn.prestamos.infrastructure.persistence.entity.PagoEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PagoRepositoryAdapter implements PagoRepository {

    private final JpaPagoRepository jpaRepository;

    public PagoRepositoryAdapter(JpaPagoRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Pago> findByPrestamoId(Long prestamoId) {
        return jpaRepository.findByPrestamoIdOrderByFechaPagoDesc(prestamoId).stream()
                .map(this::toDomain).toList();
    }

    @Override
    public Optional<Pago> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Pago save(Pago pago) {
        return toDomain(jpaRepository.save(toEntity(pago)));
    }

    private Pago toDomain(PagoEntity entity) {
        return new Pago(
                entity.getId(), entity.getPrestamoId(), entity.getMontoPago(),
                entity.getFechaPago(), entity.getMetodoPago(), entity.getNumeroRecibo(),
                entity.getRegistradoPorUsuarioId(), entity.getObservaciones(), entity.getFechaCreacion()
        );
    }

    private PagoEntity toEntity(Pago domain) {
        return PagoEntity.builder()
                .id(domain.id()).prestamoId(domain.prestamoId()).montoPago(domain.montoPago())
                .fechaPago(domain.fechaPago()).metodoPago(domain.metodoPago())
                .numeroRecibo(domain.numeroRecibo())
                .registradoPorUsuarioId(domain.registradoPorUsuarioId())
                .observaciones(domain.observaciones()).fechaCreacion(domain.fechaCreacion())
                .build();
    }
}
