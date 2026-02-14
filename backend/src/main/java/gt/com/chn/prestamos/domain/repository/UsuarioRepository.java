package gt.com.chn.prestamos.domain.repository;

import gt.com.chn.prestamos.domain.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository {

    Optional<Usuario> findByCorreoElectronico(String correo);

    Optional<Usuario> findById(Long id);

    Usuario save(Usuario usuario);

    boolean existsByCorreoElectronico(String correo);
}
