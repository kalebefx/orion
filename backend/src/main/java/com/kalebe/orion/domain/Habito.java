package com.kalebe.orion.domain;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "habito")
public class Habito {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 60)
    private String nome;

    @Column(nullable = false)
    private boolean ativo = true;

    @ManyToMany
    @JoinTable(name = "habito_atributo", joinColumns = @JoinColumn(name = "habito_id"), inverseJoinColumns = @JoinColumn(name = "atributo_id"))
    private Set<Atributo> atributos = new HashSet<>();

    /**
     * RN17: hobby que originou o hábito, ou null. LAZY: só carrega quando alguém pede.
     * Excluir o hobby deixa esta coluna null (ON DELETE SET NULL na V4).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hobby_origem_id")
    private Hobby hobbyOrigem;

    public Habito(Usuario usuario, String nome) {
        this.usuario = usuario;
        this.nome = nome;
    }

    protected Habito() {

    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public Set<Atributo> getAtributos() {
        return atributos;
    }

    public Hobby getHobbyOrigem() {
        return hobbyOrigem;
    }

    public void setHobbyOrigem(Hobby hobbyOrigem) {
        this.hobbyOrigem = hobbyOrigem;
    }

    public void trocarAtributos(Set<Atributo> novos) {
        this.atributos.clear();
        this.atributos.addAll(novos);
    }

}
