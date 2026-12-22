package io.github.pvictor728.loja.vendedor;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

    Optional<Vendedor> findByCnpj(String cnpj);

    boolean existsByCnpj(String cnpj);
}
