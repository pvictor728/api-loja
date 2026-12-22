package io.github.pvictor728.loja.usuario;

import io.github.pvictor728.loja.comprador.Comprador;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    private Papel papel;

    // Nulo no admin.
    @OneToOne(fetch = FetchType.LAZY)
    private Comprador comprador;

    protected Usuario() {
        // exigido pelo JPA
    }

    private Usuario(String email, String senhaHash, Papel papel, Comprador comprador) {
        this.email = email;
        this.senhaHash = senhaHash;
        this.papel = papel;
        this.comprador = comprador;
    }

    public static Usuario admin(String email, String senhaHash) {
        return new Usuario(email, senhaHash, Papel.ADMIN, null);
    }

    public static Usuario comprador(String email, String senhaHash, Comprador comprador) {
        return new Usuario(email, senhaHash, Papel.COMPRADOR, comprador);
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public Papel getPapel() {
        return papel;
    }

    public Comprador getComprador() {
        return comprador;
    }
}
