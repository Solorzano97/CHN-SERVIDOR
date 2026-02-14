package gt.com.chn.prestamos.domain.repository;

import gt.com.chn.prestamos.domain.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository {

    List<Cliente> findAll();

    Optional<Cliente> findById(Long id);

    Optional<Cliente> findByNumeroIdentificacion(String numeroIdentificacion);

    Cliente save(Cliente cliente);

    void deleteById(Long id);

    boolean existsByNumeroIdentificacion(String numeroIdentificacion);

    boolean existsById(Long id);
}
