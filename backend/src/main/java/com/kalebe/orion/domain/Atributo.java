package com.kalebe.orion.domain;

import java.math.BigDecimal;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "atributo")

public class Atributo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 40)
    private String nome;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 7)
    private String cor;

    @Column(precision = 4, scale = 1)
    private BigDecimal metaHorasSemanais;

    public Atributo(Usuario usuario, String nome, String cor, BigDecimal metaHorasSemanais) {
        this.usuario = usuario;
        this.nome = nome;
        this.cor = cor;
        this.metaHorasSemanais = metaHorasSemanais;
    }

    protected Atributo() {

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

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public BigDecimal getMetaHorasSemanais() {
        return metaHorasSemanais;
    }

    public void setMetaHorasSemanais(BigDecimal metaHorasSemanais) {
        this.metaHorasSemanais = metaHorasSemanais;
    }

}
