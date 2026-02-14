package gt.com.chn.prestamos.infrastructure.persistence.repository;

import gt.com.chn.prestamos.domain.model.EstadoPrestamo;
import gt.com.chn.prestamos.domain.model.Prestamo;
import gt.com.chn.prestamos.domain.repository.PrestamoRepository;
import gt.com.chn.prestamos.infrastructure.persistence.entity.PrestamoEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PrestamoRepositoryAdapter implements PrestamoRepository {

    private final JpaPrestamoRepository jpaRepository;

    public PrestamoRepositoryAdapter(JpaPrestamoRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Prestamo> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Prestamo> findByClienteId(Long clienteId) {
        return jpaRepository.findByClienteId(clienteId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Prestamo> findByEstado(EstadoPrestamo estado) {
        return jpaRepository.findByEstado(estado.name()).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Prestamo> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Prestamo> findBySolicitudId(Long solicitudId) {
        return jpaRepository.findBySolicitudId(solicitudId).map(this::toDomain);
    }

    @Override
    public Prestamo save(Prestamo prestamo) {
        return toDomain(jpaRepository.save(toEntity(prestamo)));
    }

    private Prestamo toDomain(PrestamoEntity entity) {
        return new Prestamo(
                entity.getId(), entity.getSolicitudId(), entity.getClienteId(),
                entity.getMontoAprobado(), entity.getTasaInteresAnual(), entity.getPlazoMeses(),
                entity.getCuotaMensual(), entity.getSaldoPendiente(), entity.getTotalPagado(),
                EstadoPrestamo.valueOf(entity.getEstado()), entity.getFechaAprobacion(),
                entity.getFechaVencimiento(), entity.getFechaCreacion(), entity.getFechaActualizacion()
        );
    }

    private PrestamoEntity toEntity(Prestamo domain) {
        return PrestamoEntity.builder()
                .id(domain.id()).solicitudId(domain.solicitudId()).clienteId(domain.clienteId())
                .montoAprobado(domain.montoAprobado()).tasaInteresAnual(domain.tasaInteresAnual())
                .plazoMeses(domain.plazoMeses()).cuotaMensual(domain.cuotaMensual())
                .saldoPendiente(domain.saldoPendiente()).totalPagado(domain.totalPagado())
                .estado(domain.estado().name()).fechaAprobacion(domain.fechaAprobacion())
                .fechaVencimiento(domain.fechaVencimiento())
                .fechaCreacion(domain.fechaCreacion()).fechaActualizacion(domain.fechaActualizacion())
                .build();
    }
}
