package gt.com.chn.prestamos.infrastructure.persistence.repository;

import gt.com.chn.prestamos.domain.model.EstadoSolicitud;
import gt.com.chn.prestamos.domain.model.SolicitudPrestamo;
import gt.com.chn.prestamos.domain.repository.SolicitudPrestamoRepository;
import gt.com.chn.prestamos.infrastructure.persistence.entity.SolicitudPrestamoEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class SolicitudPrestamoRepositoryAdapter implements SolicitudPrestamoRepository {

    private final JpaSolicitudPrestamoRepository jpaRepository;

    public SolicitudPrestamoRepositoryAdapter(JpaSolicitudPrestamoRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<SolicitudPrestamo> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<SolicitudPrestamo> findByClienteId(Long clienteId) {
        return jpaRepository.findByClienteId(clienteId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<SolicitudPrestamo> findByEstado(EstadoSolicitud estado) {
        return jpaRepository.findByEstado(estado.name()).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<SolicitudPrestamo> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public SolicitudPrestamo save(SolicitudPrestamo solicitud) {
        return toDomain(jpaRepository.save(toEntity(solicitud)));
    }

    @Override
    @Transactional
    public void deleteByClienteId(Long clienteId) {
        jpaRepository.deleteByClienteId(clienteId);
    }

    private SolicitudPrestamo toDomain(SolicitudPrestamoEntity entity) {
        return new SolicitudPrestamo(
                entity.getId(), entity.getClienteId(), entity.getMontoSolicitado(),
                entity.getPlazoMeses(), entity.getTasaInteresAnual(), entity.getProposito(),
                EstadoSolicitud.valueOf(entity.getEstado()), entity.getFechaSolicitud(),
                entity.getFechaResolucion(), entity.getResueltoPorUsuarioId(),
                entity.getMotivoResolucion(), entity.getFechaCreacion(), entity.getFechaActualizacion()
        );
    }

    private SolicitudPrestamoEntity toEntity(SolicitudPrestamo domain) {
        return SolicitudPrestamoEntity.builder()
                .id(domain.id()).clienteId(domain.clienteId())
                .montoSolicitado(domain.montoSolicitado()).plazoMeses(domain.plazoMeses())
                .tasaInteresAnual(domain.tasaInteresAnual()).proposito(domain.proposito())
                .estado(domain.estado().name()).fechaSolicitud(domain.fechaSolicitud())
                .fechaResolucion(domain.fechaResolucion())
                .resueltoPorUsuarioId(domain.resueltoPorUsuarioId())
                .motivoResolucion(domain.motivoResolucion())
                .fechaCreacion(domain.fechaCreacion()).fechaActualizacion(domain.fechaActualizacion())
                .build();
    }
}
