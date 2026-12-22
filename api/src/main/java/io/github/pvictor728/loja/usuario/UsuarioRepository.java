package io.github.pvictor728.loja.usuario;

import io.github.pvictor728.loja.comprador.Comprador;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @EntityGraph(attributePaths = "comprador")
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPapel(Papel papel);

    boolean existsByComprador(Comprador comprador);
}
