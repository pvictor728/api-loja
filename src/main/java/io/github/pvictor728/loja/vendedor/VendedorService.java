package io.github.pvictor728.loja.vendedor;

import io.github.pvictor728.loja.erro.ConflitoException;
import io.github.pvictor728.loja.erro.NaoEncontradoException;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VendedorService {

    private final VendedorRepository repository;

    public VendedorService(VendedorRepository repository) {
        this.repository = repository;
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
            throw new ConflitoException("Já existe um vendedor com o CNPJ " + dados.cnpj());
        }
        Vendedor vendedor = new Vendedor(dados.cnpj(), dados.nome());
        return VendedorResposta.de(repository.save(vendedor));
    }

    @Transactional
    public VendedorResposta atualizar(String cnpj, AtualizacaoVendedor dados) {
        Vendedor vendedor = obter(cnpj);
        vendedor.atualizar(dados.nome());
        return VendedorResposta.de(vendedor);
    }

    @Transactional
    public void remover(String cnpj) {
        repository.delete(obter(cnpj));
    }

    private Vendedor obter(String cnpj) {
        return repository.findByCnpj(cnpj)
                .orElseThrow(() -> new NaoEncontradoException("Não há vendedor com o CNPJ " + cnpj));
    }
}
