package io.github.pvictor728.loja.vendedor;

import io.github.pvictor728.loja.produto.ProdutoResposta;
import io.github.pvictor728.loja.produto.ProdutoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vendedores")
public class VendedorController {

    private final VendedorService service;
    private final ProdutoService produtoService;

    public VendedorController(VendedorService service, ProdutoService produtoService) {
        this.service = service;
        this.produtoService = produtoService;
    }

    @GetMapping
    public List<VendedorResposta> listar() {
        return service.listar();
    }

    @GetMapping("/{cnpj}")
    public VendedorResposta buscar(@PathVariable String cnpj) {
        return service.buscar(cnpj);
    }

    @GetMapping("/{cnpj}/produtos")
    public List<ProdutoResposta> listarProdutos(@PathVariable String cnpj) {
        return produtoService.listarPorVendedor(cnpj);
    }

    @PostMapping
    public ResponseEntity<VendedorResposta> cadastrar(@Valid @RequestBody NovoVendedor dados) {
        VendedorResposta criado = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/vendedores/" + criado.cnpj())).body(criado);
    }

    @PutMapping("/{cnpj}")
    public VendedorResposta atualizar(@PathVariable String cnpj, @Valid @RequestBody AtualizacaoVendedor dados) {
        return service.atualizar(cnpj, dados);
    }

    @DeleteMapping("/{cnpj}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String cnpj) {
        service.remover(cnpj);
    }
}
