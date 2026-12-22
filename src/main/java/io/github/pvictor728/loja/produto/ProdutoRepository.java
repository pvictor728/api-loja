package io.github.pvictor728.loja.produto;

import io.github.pvictor728.loja.vendedor.Vendedor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // Carrega o vendedor junto para evitar N+1.
    @EntityGraph(attributePaths = "vendedor")
    List<Produto> findByNomeContainingIgnoreCase(String nome, Sort sort);

    @EntityGraph(attributePaths = "vendedor")
    Optional<Produto> findByCodigo(String codigo);

    @Query("""
            SELECT p
            FROM Produto p
            JOIN FETCH p.vendedor v
            WHERE v.cnpj = :cnpj
            ORDER BY p.nome
            """)
    List<Produto> listarPorVendedor(@Param("cnpj") String cnpj);

    boolean existsByCodigo(String codigo);

    boolean existsByVendedor(Vendedor vendedor);
}
