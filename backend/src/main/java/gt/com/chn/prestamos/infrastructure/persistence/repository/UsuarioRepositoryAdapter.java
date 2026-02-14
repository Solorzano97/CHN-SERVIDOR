package gt.com.chn.prestamos.infrastructure.persistence.repository;

import gt.com.chn.prestamos.domain.model.Rol;
import gt.com.chn.prestamos.domain.model.Usuario;
import gt.com.chn.prestamos.domain.repository.UsuarioRepository;
import gt.com.chn.prestamos.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UsuarioRepositoryAdapter implements UsuarioRepository {

    private final JpaUsuarioRepository jpaRepository;

    public UsuarioRepositoryAdapter(JpaUsuarioRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Usuario> findByCorreoElectronico(String correo) {
        return jpaRepository.findByCorreoElectronico(correo).map(this::toDomain);
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Usuario save(Usuario usuario) {
        return toDomain(jpaRepository.save(toEntity(usuario)));
    }

    @Override
    public boolean existsByCorreoElectronico(String correo) {
        return jpaRepository.existsByCorreoElectronico(correo);
    }

    private Usuario toDomain(UsuarioEntity entity) {
        return new Usuario(
                entity.getId(), entity.getCorreoElectronico(), entity.getContrasenaHash(),
                entity.getNombreCompleto(), Rol.valueOf(entity.getRol()),
                entity.isActivo(), entity.getFechaCreacion(), entity.getFechaActualizacion()
        );
    }

    private UsuarioEntity toEntity(Usuario domain) {
        return UsuarioEntity.builder()
                .id(domain.id()).correoElectronico(domain.correoElectronico())
                .contrasenaHash(domain.contrasenaHash()).nombreCompleto(domain.nombreCompleto())
                .rol(domain.rol().name()).activo(domain.activo())
                .fechaCreacion(domain.fechaCreacion()).fechaActualizacion(domain.fechaActualizacion())
                .build();
    }
}
