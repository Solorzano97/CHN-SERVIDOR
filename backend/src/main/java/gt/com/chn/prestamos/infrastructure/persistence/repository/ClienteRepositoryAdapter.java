package gt.com.chn.prestamos.infrastructure.persistence.repository;

import gt.com.chn.prestamos.domain.model.Cliente;
import gt.com.chn.prestamos.domain.repository.ClienteRepository;
import gt.com.chn.prestamos.infrastructure.persistence.entity.ClienteEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ClienteRepositoryAdapter implements ClienteRepository {

    private final JpaClienteRepository jpaRepository;

    public ClienteRepositoryAdapter(JpaClienteRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Cliente> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Cliente> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Cliente> findByNumeroIdentificacion(String numeroIdentificacion) {
        return jpaRepository.findByNumeroIdentificacion(numeroIdentificacion).map(this::toDomain);
    }

    @Override
    public Cliente save(Cliente cliente) {
        ClienteEntity entity = toEntity(cliente);
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByNumeroIdentificacion(String numeroIdentificacion) {
        return jpaRepository.existsByNumeroIdentificacion(numeroIdentificacion);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    private Cliente toDomain(ClienteEntity entity) {
        return new Cliente(
                entity.getId(), entity.getNombre(), entity.getApellido(),
                entity.getNumeroIdentificacion(), entity.getFechaNacimiento(),
                entity.getDireccion(), entity.getCorreoElectronico(), entity.getTelefono(),
                entity.isActivo(), entity.getFechaCreacion(), entity.getFechaActualizacion()
        );
    }

    private ClienteEntity toEntity(Cliente domain) {
        return ClienteEntity.builder()
                .id(domain.id()).nombre(domain.nombre()).apellido(domain.apellido())
                .numeroIdentificacion(domain.numeroIdentificacion())
                .fechaNacimiento(domain.fechaNacimiento()).direccion(domain.direccion())
                .correoElectronico(domain.correoElectronico()).telefono(domain.telefono())
                .activo(domain.activo())
                .fechaCreacion(domain.fechaCreacion()).fechaActualizacion(domain.fechaActualizacion())
                .build();
    }
}
