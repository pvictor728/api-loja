package io.github.pvictor728.loja.seguranca;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component("acesso")
public class Acesso {

    public boolean permitido(String cpf) {
        Authentication login = SecurityContextHolder.getContext().getAuthentication();
        if (login.getAuthorities().stream().anyMatch(papel -> "ROLE_ADMIN".equals(papel.getAuthority()))) {
            return true;
        }
        return login instanceof JwtAuthenticationToken jwt && cpf.equals(jwt.getToken().getClaimAsString("cpf"));
    }
}
