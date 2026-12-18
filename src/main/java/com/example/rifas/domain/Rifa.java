package com.example.rifas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "rifas")
public class Rifa {

    @Id
    private Integer id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String premio;

    @Column(nullable = false)
    private BigDecimal valor;

    @Column(name = "total_numeros", nullable = false)
    private Integer totalNumeros;

    public Rifa() {
    }

    public Rifa(Integer id, String nome, String premio, BigDecimal valor, Integer totalNumeros) {
        this.id = id;
        this.nome = nome;
        this.premio = premio;
        this.valor = valor;
        this.totalNumeros = totalNumeros;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getPremio() {
        return premio;
    }

    public void setPremio(String premio) {
        this.premio = premio;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public Integer getTotalNumeros() {
        return totalNumeros;
    }

    public void setTotalNumeros(Integer totalNumeros) {
        this.totalNumeros = totalNumeros;
    }
}
