package io.github.pvictor728.loja.produto;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProdutoResposta> listar(@RequestParam(defaultValue = "") String nome) {
        return service.listar(nome);
    }

    @GetMapping("/{codigo}")
    public ProdutoResposta buscar(@PathVariable String codigo) {
        return service.buscar(codigo);
    }

    @PostMapping
    public ResponseEntity<ProdutoResposta> cadastrar(@Valid @RequestBody NovoProduto dados) {
        ProdutoResposta criado = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/produtos/" + criado.codigo())).body(criado);
    }

    @PutMapping("/{codigo}")
    public ProdutoResposta atualizar(@PathVariable String codigo, @Valid @RequestBody AtualizacaoProduto dados) {
        return service.atualizar(codigo, dados);
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String codigo) {
        service.remover(codigo);
    }
}
