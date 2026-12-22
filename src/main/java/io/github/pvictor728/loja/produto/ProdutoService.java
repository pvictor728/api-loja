package io.github.pvictor728.loja.produto;

import io.github.pvictor728.loja.compra.CompraRepository;
import io.github.pvictor728.loja.erro.ConflitoException;
import io.github.pvictor728.loja.erro.NaoEncontradoException;
import io.github.pvictor728.loja.vendedor.Vendedor;
import io.github.pvictor728.loja.vendedor.VendedorService;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProdutoService {

    private final ProdutoRepository repository;
    private final VendedorService vendedorService;
    private final CompraRepository compraRepository;

    public ProdutoService(
            ProdutoRepository repository, VendedorService vendedorService, CompraRepository compraRepository) {
        this.repository = repository;
        this.vendedorService = vendedorService;
        this.compraRepository = compraRepository;
    }

    public List<ProdutoResposta> listar(String nome) {
        return repository.findByNomeContainingIgnoreCase(nome, Sort.by("nome")).stream()
                .map(ProdutoResposta::de)
                .toList();
    }

    public List<ProdutoResposta> listarPorVendedor(String cnpj) {
        vendedorService.obter(cnpj); // 404 se não existir
        return repository.listarPorVendedor(cnpj).stream().map(ProdutoResposta::de).toList();
    }

    public ProdutoResposta buscar(String codigo) {
        return ProdutoResposta.de(obter(codigo));
    }

    @Transactional
    public ProdutoResposta cadastrar(NovoProduto dados) {
        if (repository.existsByCodigo(dados.codigo())) {
            throw new ConflitoException("Código " + dados.codigo() + " já cadastrado");
        }
        Vendedor vendedor = vendedorService.obter(dados.cnpjVendedor());
        Produto produto = new Produto(dados.codigo(), dados.nome(), dados.preco(), vendedor);
        return ProdutoResposta.de(repository.save(produto));
    }

    @Transactional
    public ProdutoResposta atualizar(String codigo, AtualizacaoProduto dados) {
        Produto produto = obter(codigo);
        produto.atualizar(dados.nome(), dados.preco(), vendedorService.obter(dados.cnpjVendedor()));
        return ProdutoResposta.de(produto);
    }

    @Transactional
    public void remover(String codigo) {
        Produto produto = obter(codigo);
        if (compraRepository.existsByItensProduto(produto)) {
            throw new ConflitoException("Produto com vendas não pode ser removido");
        }
        repository.delete(produto);
    }

    public Produto obter(String codigo) {
        return repository.findByCodigo(codigo)
                .orElseThrow(() -> new NaoEncontradoException("Produto " + codigo + " não encontrado"));
    }
}
