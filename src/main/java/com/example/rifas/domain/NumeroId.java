package com.example.rifas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class NumeroId implements Serializable {

    @Column(name = "rifa_id", nullable = false)
    private Integer rifaId;

    @Column(name = "numero", nullable = false)
    private Integer numero;

    public NumeroId() {
    }

    public NumeroId(Integer rifaId, Integer numero) {
        this.rifaId = rifaId;
        this.numero = numero;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NumeroId other)) {
            return false;
        }
        return Objects.equals(rifaId, other.rifaId) && Objects.equals(numero, other.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rifaId, numero);
    }
}
