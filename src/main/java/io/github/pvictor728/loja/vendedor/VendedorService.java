package io.github.pvictor728.loja.vendedor;

import io.github.pvictor728.loja.compra.CompraRepository;
import io.github.pvictor728.loja.erro.ConflitoException;
import io.github.pvictor728.loja.erro.NaoEncontradoException;
import io.github.pvictor728.loja.produto.ProdutoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VendedorService {

    private final VendedorRepository repository;
    private final CompraRepository compraRepository;
    private final ProdutoRepository produtoRepository;

    public VendedorService(
            VendedorRepository repository, ProdutoRepository produtoRepository, CompraRepository compraRepository) {
        this.repository = repository;
        this.compraRepository = compraRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<VendedorResposta> listar() {
        return repository.findAll(Sort.by("nome")).stream().map(VendedorResposta::de).toList();
    }

    public VendedorResposta buscar(String cnpj) {
        return VendedorResposta.de(obter(cnpj));
    }

    @Transactional
    public VendedorResposta cadastrar(NovoVendedor dados) {
        if (repository.existsByCnpj(dados.cnpj())) {
            throw new ConflitoException("CNPJ " + dados.cnpj() + " já cadastrado");
        }
        Vendedor vendedor = new Vendedor(dados.cnpj(), dados.nome());
        return VendedorResposta.de(repository.save(vendedor));
    }

    @Transactional
    public VendedorResposta atualizar(String cnpj, AtualizacaoVendedor dados) {
        Vendedor vendedor = obterComTrava(cnpj);
        vendedor.atualizar(dados.nome());
        return VendedorResposta.de(vendedor);
    }

    @Transactional
    public void remover(String cnpj) {
        Vendedor vendedor = obter(cnpj);
        if (produtoRepository.existsByVendedor(vendedor)) {
            throw new ConflitoException("Vendedor com produtos não pode ser removido");
        }
        if (compraRepository.existsByVendedor(vendedor)) {
            throw new ConflitoException("Vendedor com vendas não pode ser removido");
        }
        repository.delete(vendedor);
    }

    public Vendedor obter(String cnpj) {
        return repository.findByCnpj(cnpj)
                .orElseThrow(() -> new NaoEncontradoException("Vendedor " + cnpj + " não encontrado"));
    }

    // Impede que outra transação altere o saldo ao mesmo tempo.
    public Vendedor obterComTrava(String cnpj) {
        return repository.buscarComTrava(cnpj)
                .orElseThrow(() -> new NaoEncontradoException("Vendedor " + cnpj + " não encontrado"));
    }
}
