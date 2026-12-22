package io.github.pvictor728.loja.compra;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/compras")
public class CompraController {

    private final CompraService service;

    public CompraController(CompraService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    @PostAuthorize("@acesso.permitido(returnObject.cpfComprador())")
    public CompraResposta buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @PreAuthorize("@acesso.permitido(#dados.cpfComprador())")
    public ResponseEntity<CompraResposta> comprar(@Valid @RequestBody NovaCompra dados) {
        CompraResposta criada = service.comprar(dados);
        return ResponseEntity.created(URI.create("/compras/" + criada.id())).body(criada);
    }
}
