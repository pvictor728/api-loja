package io.github.pvictor728.loja.comprador;

import io.github.pvictor728.loja.erro.RegraNegocioException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class Comprador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cpf;
    private String nome;
    private BigDecimal saldo;

    protected Comprador() {
        // exigido pelo JPA
    }

    public Comprador(String cpf, String nome, BigDecimal saldo) {
        this.cpf = cpf;
        this.nome = nome;
        this.saldo = saldo;
    }

    public void atualizar(String nome) {
        this.nome = nome;
    }

    public void debitar(BigDecimal valor) {
        if (saldo.compareTo(valor) < 0) {
            throw new RegraNegocioException("Saldo insuficiente");
        }
        saldo = saldo.subtract(valor);
    }

    public String getCpf() {
        return cpf;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }
}
