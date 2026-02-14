package gt.com.chn.prestamos.infrastructure.config;

import gt.com.chn.prestamos.domain.model.Rol;
import gt.com.chn.prestamos.domain.model.Usuario;
import gt.com.chn.prestamos.domain.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataSeederConfig {

    @Bean
    CommandLineRunner seedData(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!usuarioRepository.existsByCorreoElectronico("admin@chn.com.gt")) {
                LocalDateTime ahora = LocalDateTime.now();
                Usuario admin = new Usuario(
                        null,
                        "admin@chn.com.gt",
                        passwordEncoder.encode("Admin123!"),
                        "Administrador CHN",
                        Rol.ADMIN,
                        true,
                        ahora,
                        ahora
                );
                usuarioRepository.save(admin);
            }
        };
    }
}
