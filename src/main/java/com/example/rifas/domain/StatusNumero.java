package com.example.rifas.domain;

import java.util.Locale;

public enum StatusNumero {
    DISPONIVEL,
    RESERVADO,
    COMPRADO;

    public String valor() {
        return name().toLowerCase(Locale.ROOT);
    }
}
