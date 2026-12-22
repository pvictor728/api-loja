package io.github.pvictor728.loja.produto;

import io.github.pvictor728.loja.erro.ConflitoException;
import io.github.pvictor728.loja.erro.NaoEncontradoException;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public List<ProdutoResposta> listar() {
        return repository.findAll(Sort.by("nome")).stream().map(ProdutoResposta::de).toList();
    }

    public ProdutoResposta buscar(String codigo) {
        return ProdutoResposta.de(obter(codigo));
    }

    @Transactional
    public ProdutoResposta cadastrar(NovoProduto dados) {
        if (repository.existsByCodigo(dados.codigo())) {
            throw new ConflitoException("Já existe um produto com o código " + dados.codigo());
        }
        Produto produto = new Produto(dados.codigo(), dados.nome(), dados.preco());
        return ProdutoResposta.de(repository.save(produto));
    }

    @Transactional
    public ProdutoResposta atualizar(String codigo, AtualizacaoProduto dados) {
        Produto produto = obter(codigo);
        produto.atualizar(dados.nome(), dados.preco());
        return ProdutoResposta.de(produto);
    }

    @Transactional
    public void remover(String codigo) {
        repository.delete(obter(codigo));
    }

    private Produto obter(String codigo) {
        return repository.findByCodigo(codigo)
                .orElseThrow(() -> new NaoEncontradoException("Não há produto com o código " + codigo));
    }
}
