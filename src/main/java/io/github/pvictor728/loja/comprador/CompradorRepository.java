package io.github.pvictor728.loja.comprador;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompradorRepository extends JpaRepository<Comprador, Long> {

    Optional<Comprador> findByCpf(String cpf);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Comprador c WHERE c.cpf = :cpf")
    Optional<Comprador> buscarComTrava(@Param("cpf") String cpf);

    boolean existsByCpf(String cpf);
}
