package com.kalebe.orion.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Divisória do caderno (RN29, RN30). O CRUD de divisórias entra na S09.
 */
@Entity
@Table(name = "divisoria")
public class Divisoria {

    /** Nome da divisória criada junto com o caderno (RN29). */
    public static final String NOME_PADRAO = "Geral";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "caderno_id", nullable = false)
    private Caderno caderno;

    @Column(nullable = false, length = 40)
    private String nome;

    @Column(nullable = false)
    private Integer posicao;

    protected Divisoria() {
    }

    public Divisoria(Caderno caderno, String nome, Integer posicao) {
        this.caderno = caderno;
        this.nome = nome;
        this.posicao = posicao;
    }

    public Long getId() {
        return id;
    }

    public Caderno getCaderno() {
        return caderno;
    }

    public String getNome() {
        return nome;
    }

    public Integer getPosicao() {
        return posicao;
    }
}
