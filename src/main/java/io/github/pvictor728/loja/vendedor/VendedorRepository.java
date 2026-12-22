package io.github.pvictor728.loja.vendedor;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

    Optional<Vendedor> findByCnpj(String cnpj);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vendedor v WHERE v.cnpj = :cnpj")
    Optional<Vendedor> buscarComTrava(@Param("cnpj") String cnpj);

    boolean existsByCnpj(String cnpj);
}
