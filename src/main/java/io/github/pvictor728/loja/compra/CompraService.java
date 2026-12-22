package io.github.pvictor728.loja.compra;

import io.github.pvictor728.loja.comprador.Comprador;
import io.github.pvictor728.loja.comprador.CompradorService;
import io.github.pvictor728.loja.erro.NaoEncontradoException;
import io.github.pvictor728.loja.erro.RegraNegocioException;
import io.github.pvictor728.loja.produto.Produto;
import io.github.pvictor728.loja.produto.ProdutoService;
import io.github.pvictor728.loja.vendedor.Vendedor;
import io.github.pvictor728.loja.vendedor.VendedorService;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompraService {

    private final CompraRepository repository;
    private final CompradorService compradorService;
    private final VendedorService vendedorService;
    private final ProdutoService produtoService;

    public CompraService(
            CompraRepository repository,
            CompradorService compradorService,
            VendedorService vendedorService,
            ProdutoService produtoService) {
        this.repository = repository;
        this.compradorService = compradorService;
        this.vendedorService = vendedorService;
        this.produtoService = produtoService;
    }

    public CompraResposta buscar(Long id) {
        return repository.findById(id)
                .map(CompraResposta::de)
                .orElseThrow(() -> new NaoEncontradoException("Compra " + id + " não encontrada"));
    }

    public List<CompraResposta> listarPorComprador(String cpf) {
        compradorService.obter(cpf); // 404 se não existir
        return repository.listarPorComprador(cpf).stream().map(CompraResposta::de).toList();
    }

    @Transactional
    public CompraResposta comprar(NovaCompra dados) {
        validarVencimento(dados.formaPagamento(), dados.vencimentoBoleto());

        // Trava sempre nesta ordem, para evitar deadlock, e antes de ler os produtos.
        Comprador comprador = compradorService.obterComTrava(dados.cpfComprador());
        Vendedor vendedor = vendedorService.obterComTrava(dados.cnpjVendedor());

        Compra compra = new Compra(comprador, vendedor, dados.formaPagamento(), dados.vencimentoBoleto());
        Set<String> codigos = new HashSet<>();
        for (NovaCompra.Item item : dados.itens()) {
            if (!codigos.add(item.codigoProduto())) {
                throw new RegraNegocioException("Produto " + item.codigoProduto() + " repetido na compra");
            }
            Produto produto = produtoService.obter(item.codigoProduto());
            if (produto.getVendedor() == null || !produto.getVendedor().getCnpj().equals(vendedor.getCnpj())) {
                throw new RegraNegocioException(
                        "Produto " + item.codigoProduto() + " não é do vendedor " + dados.cnpjVendedor());
            }
            compra.adicionar(produto, item.quantidade());
        }
        compra.finalizar();
        return CompraResposta.de(repository.save(compra));
    }

    private void validarVencimento(FormaPagamento formaPagamento, LocalDate vencimento) {
        if (formaPagamento != FormaPagamento.BOLETO) {
            if (vencimento != null) {
                throw new RegraNegocioException("O vencimento só vale para boleto");
            }
            return;
        }
        if (vencimento == null) {
            throw new RegraNegocioException("Informe o vencimento do boleto");
        }
        if (vencimento.isBefore(LocalDate.now())) {
            throw new RegraNegocioException("O vencimento do boleto já passou");
        }
    }
}
