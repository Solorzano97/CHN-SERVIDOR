package gt.com.chn.prestamos.application.usecase;

import gt.com.chn.prestamos.application.dto.Dtos.*;
import gt.com.chn.prestamos.domain.exception.ReglaNegocioException;
import gt.com.chn.prestamos.domain.model.Rol;
import gt.com.chn.prestamos.domain.model.Usuario;
import gt.com.chn.prestamos.domain.repository.UsuarioRepository;
import gt.com.chn.prestamos.infrastructure.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuthUseCase {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthUseCase(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreoElectronico(request.correoElectronico())
                .orElseThrow(() -> new ReglaNegocioException("Credenciales inválidas."));

        if (!passwordEncoder.matches(request.contrasena(), usuario.contrasenaHash())) {
            throw new ReglaNegocioException("Credenciales inválidas.");
        }

        if (!usuario.activo()) {
            throw new ReglaNegocioException("La cuenta de usuario está desactivada.");
        }

        String token = jwtTokenProvider.generateToken(usuario.id(), usuario.correoElectronico(), usuario.rol().name());

        return new AuthResponse(token, "Bearer", usuario.id(), usuario.nombreCompleto(), usuario.rol().name());
    }

    public AuthResponse registrar(RegisterRequest request) {
        if (usuarioRepository.existsByCorreoElectronico(request.correoElectronico())) {
            throw new ReglaNegocioException("Ya existe un usuario con ese correo electrónico.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        Usuario usuario = new Usuario(
                null,
                request.correoElectronico(),
                passwordEncoder.encode(request.contrasena()),
                request.nombreCompleto(),
                Rol.valueOf(request.rol().toUpperCase()),
                true,
                ahora,
                ahora
        );

        Usuario guardado = usuarioRepository.save(usuario);
        String token = jwtTokenProvider.generateToken(guardado.id(), guardado.correoElectronico(), guardado.rol().name());

        return new AuthResponse(token, "Bearer", guardado.id(), guardado.nombreCompleto(), guardado.rol().name());
    }
}
