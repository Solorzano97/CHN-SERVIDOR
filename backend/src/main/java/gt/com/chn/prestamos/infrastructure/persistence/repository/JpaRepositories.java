package gt.com.chn.prestamos.infrastructure.persistence.repository;

import gt.com.chn.prestamos.infrastructure.persistence.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
interface JpaClienteRepository extends JpaRepository<ClienteEntity, Long> {
    Optional<ClienteEntity> findByNumeroIdentificacion(String numeroIdentificacion);
    boolean existsByNumeroIdentificacion(String numeroIdentificacion);
}

@Repository
interface JpaUsuarioRepository extends JpaRepository<UsuarioEntity, Long> {
    Optional<UsuarioEntity> findByCorreoElectronico(String correoElectronico);
    boolean existsByCorreoElectronico(String correoElectronico);
}

@Repository
interface JpaSolicitudPrestamoRepository extends JpaRepository<SolicitudPrestamoEntity, Long> {
    List<SolicitudPrestamoEntity> findByClienteId(Long clienteId);
    List<SolicitudPrestamoEntity> findByEstado(String estado);
    void deleteByClienteId(Long clienteId);
}

@Repository
interface JpaPrestamoRepository extends JpaRepository<PrestamoEntity, Long> {
    List<PrestamoEntity> findByClienteId(Long clienteId);
    List<PrestamoEntity> findByEstado(String estado);
    Optional<PrestamoEntity> findBySolicitudId(Long solicitudId);
}

@Repository
interface JpaPagoRepository extends JpaRepository<PagoEntity, Long> {
    List<PagoEntity> findByPrestamoIdOrderByFechaPagoDesc(Long prestamoId);
}
