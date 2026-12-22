package io.github.pvictor728.loja.seguranca;

import io.github.pvictor728.loja.usuario.Usuario;
import io.github.pvictor728.loja.usuario.UsuarioService;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private static final Duration VALIDADE = Duration.ofHours(1);

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final String hashSemUsuario;

    public LoginService(UsuarioService usuarioService, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.hashSemUsuario = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public TokenResposta entrar(Credenciais dados) {
        Optional<Usuario> usuario = usuarioService.buscarPorEmail(dados.email());
        // Compara mesmo sem usuário: o tempo de resposta não revela se o e-mail existe.
        String hash = usuario.map(Usuario::getSenhaHash).orElse(hashSemUsuario);
        boolean senhaCorreta = passwordEncoder.matches(dados.senha(), hash);
        if (usuario.isEmpty() || !senhaCorreta) {
            throw new BadCredentialsException("E-mail ou senha incorretos");
        }
        return gerarToken(usuario.get());
    }

    private TokenResposta gerarToken(Usuario usuario) {
        Instant agora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant expiraEm = agora.plus(VALIDADE);
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(usuario.getEmail())
                .issuedAt(agora)
                .expiresAt(expiraEm)
                .claim("papel", usuario.getPapel().name());
        if (usuario.getComprador() != null) {
            claims.claim("cpf", usuario.getComprador().getCpf());
        }
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, claims.build())).getTokenValue();
        return new TokenResposta(token, expiraEm);
    }
}
