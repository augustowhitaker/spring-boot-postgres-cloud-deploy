package com.example.rifas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "sorteio_resultado")
public class SorteioResultado {

    @Id
    @Column(name = "rifa_id")
    private Integer rifaId;

    private Integer numero;

    private String nome;

    private String whatsapp;

    private Instant data;

    public SorteioResultado() {
    }

    public SorteioResultado(Integer rifaId, Integer numero, String nome, String whatsapp, Instant data) {
        this.rifaId = rifaId;
        this.numero = numero;
        this.nome = nome;
        this.whatsapp = whatsapp;
        this.data = data;
    }

    public Integer getRifaId() {
        return rifaId;
    }

    public void setRifaId(Integer rifaId) {
        this.rifaId = rifaId;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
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

    public Instant getData() {
        return data;
    }

    public void setData(Instant data) {
        this.data = data;
    }
}
