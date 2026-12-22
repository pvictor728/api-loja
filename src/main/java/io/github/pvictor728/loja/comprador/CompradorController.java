package io.github.pvictor728.loja.comprador;

import io.github.pvictor728.loja.compra.CompraResposta;
import io.github.pvictor728.loja.compra.CompraService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/compradores")
public class CompradorController {

    private final CompradorService service;
    private final CompraService compraService;

    public CompradorController(CompradorService service, CompraService compraService) {
        this.service = service;
        this.compraService = compraService;
    }

    @GetMapping
    public List<CompradorResposta> listar() {
        return service.listar();
    }

    @GetMapping("/{cpf}")
    @PreAuthorize("@acesso.permitido(#cpf)")
    public CompradorResposta buscar(@PathVariable String cpf) {
        return service.buscar(cpf);
    }

    @GetMapping("/{cpf}/compras")
    @PreAuthorize("@acesso.permitido(#cpf)")
    public List<CompraResposta> listarCompras(@PathVariable String cpf) {
        return compraService.listarPorComprador(cpf);
    }

    @PostMapping
    public ResponseEntity<CompradorResposta> cadastrar(@Valid @RequestBody NovoComprador dados) {
        CompradorResposta criado = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/compradores/" + criado.cpf())).body(criado);
    }

    @PutMapping("/{cpf}")
    public CompradorResposta atualizar(@PathVariable String cpf, @Valid @RequestBody AtualizacaoComprador dados) {
        return service.atualizar(cpf, dados);
    }

    @DeleteMapping("/{cpf}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String cpf) {
        service.remover(cpf);
    }
}
