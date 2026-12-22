package io.github.pvictor728.loja.comprador;

import io.github.pvictor728.loja.compra.CompraRepository;
import io.github.pvictor728.loja.erro.ConflitoException;
import io.github.pvictor728.loja.erro.NaoEncontradoException;
import io.github.pvictor728.loja.usuario.UsuarioRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompradorService {

    private final CompradorRepository repository;
    private final CompraRepository compraRepository;
    private final UsuarioRepository usuarioRepository;

    public CompradorService(
            CompradorRepository repository, CompraRepository compraRepository, UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.compraRepository = compraRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<CompradorResposta> listar() {
        return repository.findAll(Sort.by("nome")).stream().map(CompradorResposta::de).toList();
    }

    public CompradorResposta buscar(String cpf) {
        return CompradorResposta.de(obter(cpf));
    }

    @Transactional
    public CompradorResposta cadastrar(NovoComprador dados) {
        if (repository.existsByCpf(dados.cpf())) {
            throw new ConflitoException("CPF " + dados.cpf() + " já cadastrado");
        }
        Comprador comprador = new Comprador(dados.cpf(), dados.nome(), dados.saldo());
        return CompradorResposta.de(repository.save(comprador));
    }

    @Transactional
    public CompradorResposta atualizar(String cpf, AtualizacaoComprador dados) {
        Comprador comprador = obterComTrava(cpf);
        comprador.atualizar(dados.nome());
        return CompradorResposta.de(comprador);
    }

    @Transactional
    public void remover(String cpf) {
        Comprador comprador = obter(cpf);
        if (compraRepository.existsByComprador(comprador)) {
            throw new ConflitoException("Comprador com compras não pode ser removido");
        }
        if (usuarioRepository.existsByComprador(comprador)) {
            throw new ConflitoException("Comprador com usuário não pode ser removido");
        }
        repository.delete(comprador);
    }

    public Comprador obter(String cpf) {
        return repository.findByCpf(cpf)
                .orElseThrow(() -> new NaoEncontradoException("Comprador " + cpf + " não encontrado"));
    }

    // Impede que outra transação altere o saldo ao mesmo tempo.
    public Comprador obterComTrava(String cpf) {
        return repository.buscarComTrava(cpf)
                .orElseThrow(() -> new NaoEncontradoException("Comprador " + cpf + " não encontrado"));
    }
}
