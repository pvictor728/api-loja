package io.github.pvictor728.loja.vendedor;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Vendedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cnpj;
    private String nome;

    protected Vendedor() {
        // exigido pelo JPA
    }

    public Vendedor(String cnpj, String nome) {
        this.cnpj = cnpj;
        this.nome = nome;
    }

    public void atualizar(String nome) {
        this.nome = nome;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getNome() {
        return nome;
    }
}
