package com.example.demo.repository.entity;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
public class Ticket {

    public enum Acao {
        INSTALAR,
        FORMATAR
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Acao acao;

    @Column(nullable = false, length = 255)
    private String objeto;
    
    @Column(nullable = true, length = 255)
    private String detalhes;

    @ManyToOne
    @JoinColumn(name = "criador_id")
    private User criador;

    @ManyToOne
    @JoinColumn(name = "destinatario_id")
    private User destinatario;


    @ManyToOne
    @JoinColumn(name = "responsavel_id")
    private User responsavel;

    @Column
    private Timestamp createdAt;
    
    @Column(nullable = true)
    private Timestamp updatedAt;
    
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setAcao(Acao acao) {
        this.acao = acao;
    }
    public Acao getAcao() {
        return acao;
    }
    public void setCriador(User criador) {
        this.criador = criador;
    }
    public User getCriador() {
        return criador;
    }
    public void setDestinatario(User destinatario) {
        this.destinatario = destinatario;
    }
    public User getDestinatario() {
        return destinatario;
    }
    public void setObjeto(String objeto) {
        this.objeto = objeto;
    }
    public String getObjeto() {
        return objeto;
    }
    public void setDetalhes(String detalhes) {
        this.detalhes = detalhes;
    }
    public String getDetalhes() {
        return detalhes;
    }

    public void setResponsavel(User responsavel) {
        this.responsavel = responsavel;
    }
    public User getResponsavel() {
        return responsavel;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    public Timestamp getUpdatedAt() {
        return updatedAt;
    }
    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
