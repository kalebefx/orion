package com.kalebe.orion.domain;

import org.springframework.security.core.parameters.P;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80)
    private String nome;
    @Column(nullable = false, length = 255)
    private String email;
    @Column(nullable = false, length = 255)
    private String senhaHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private DiaSemana inicioSemana = DiaSemana.SEGUNDA;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Aparencia aparencia = Aparencia.CLARO;

    @Column(nullable = false, length = 50)
    private String fusoHorario = "America/Sao_Paulo";

    @Column(nullable = false)
    private boolean lembretesAtivos = false;

    public Usuario(String nome, String email, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
    }

    protected Usuario() {

    }

    public void atualizarPerfil(String nome, String email, DiaSemana inicioSemana, Aparencia aparencia,
            String fusoHorario, boolean lembretesAtivos) {
        this.nome = nome;
        this.email = email;
        this.inicioSemana = inicioSemana;
        this.aparencia = aparencia;
        this.fusoHorario = fusoHorario;
        this.lembretesAtivos = lembretesAtivos;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    /** Só o hash BCrypt (RN05). A senha em texto nunca é guardada. */
    public String getSenhaHash() {
        return senhaHash;
    }

    public DiaSemana getInicioSemana() {
        return inicioSemana;
    }

    public Aparencia getAparencia() {
        return aparencia;
    }

    public String getFusoHorario() {
        return fusoHorario;
    }

    public boolean isLembretesAtivos() {
        return lembretesAtivos;
    }

}
