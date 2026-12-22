package io.github.pvictor728.loja.compra;

import io.github.pvictor728.loja.comprador.Comprador;
import io.github.pvictor728.loja.produto.Produto;
import io.github.pvictor728.loja.vendedor.Vendedor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompraRepository extends JpaRepository<Compra, Long> {

    @Override
    @EntityGraph(attributePaths = {"comprador", "vendedor", "itens", "itens.produto"})
    Optional<Compra> findById(Long id);

    @Query("""
            SELECT c
            FROM Compra c
            JOIN FETCH c.comprador comprador
            JOIN FETCH c.vendedor
            JOIN FETCH c.itens item
            JOIN FETCH item.produto
            WHERE comprador.cpf = :cpf
            ORDER BY c.id DESC
            """)
    List<Compra> listarPorComprador(@Param("cpf") String cpf);

    boolean existsByComprador(Comprador comprador);

    boolean existsByVendedor(Vendedor vendedor);

    boolean existsByItensProduto(Produto produto);
}
