package com.example.rifas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "numeros")
public class Numero {

    @EmbeddedId
    private NumeroId id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusNumero status = StatusNumero.DISPONIVEL;

    private String nome;

    private String whatsapp;

    @Column(name = "reservado_em")
    private Instant reservadoEm;

    @Column(name = "comprado_em")
    private Instant compradoEm;

    public Numero() {
    }

    public Numero(NumeroId id, StatusNumero status) {
        this.id = id;
        this.status = status;
    }

    public NumeroId getId() {
        return id;
    }

    public void setId(NumeroId id) {
        this.id = id;
    }

    public StatusNumero getStatus() {
        return status;
    }

    public void setStatus(StatusNumero status) {
        this.status = status;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }

    public Instant getReservadoEm() {
        return reservadoEm;
    }

    public void setReservadoEm(Instant reservadoEm) {
        this.reservadoEm = reservadoEm;
    }

    public Instant getCompradoEm() {
        return compradoEm;
    }

    public void setCompradoEm(Instant compradoEm) {
        this.compradoEm = compradoEm;
    }
}
