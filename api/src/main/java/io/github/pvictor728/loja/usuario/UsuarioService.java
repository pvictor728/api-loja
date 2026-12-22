package io.github.pvictor728.loja.usuario;

import io.github.pvictor728.loja.comprador.Comprador;
import io.github.pvictor728.loja.comprador.CompradorService;
import io.github.pvictor728.loja.erro.ConflitoException;
import io.github.pvictor728.loja.erro.NaoEncontradoException;
import io.github.pvictor728.loja.erro.RegraNegocioException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository repository;
    private final CompradorService compradorService;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository repository, CompradorService compradorService, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.compradorService = compradorService;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return repository.findByEmail(normalizar(email));
    }

    public UsuarioLogado buscarLogado(String email) {
        return buscarPorEmail(email)
                .map(UsuarioLogado::de)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado"));
    }

    @Transactional
    public UsuarioResposta cadastrar(NovoUsuario dados) {
        String email = normalizar(dados.email());
        if (repository.existsByEmail(email)) {
            throw new ConflitoException("E-mail já cadastrado");
        }
        Comprador comprador = compradorService.obter(dados.cpfComprador());
        if (repository.existsByComprador(comprador)) {
            throw new ConflitoException("Comprador já tem usuário");
        }
        repository.save(Usuario.comprador(email, gerarHash(dados.senha()), comprador));
        return new UsuarioResposta(email, Papel.COMPRADOR, comprador.getCpf());
    }

    @Transactional
    public void criarAdminSeNaoHouver(String email, String senha) {
        if (!repository.existsByPapel(Papel.ADMIN)) {
            repository.save(Usuario.admin(normalizar(email), gerarHash(senha)));
        }
    }

    private String gerarHash(String senha) {
        // O BCrypt só considera os primeiros 72 bytes.
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegraNegocioException("A senha pode ter no máximo 72 bytes");
        }
        return passwordEncoder.encode(senha);
    }

    private static String normalizar(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
