package com.example.rifas.dto;

import java.math.BigDecimal;

public record RifaResponse(
        Integer id,
        String nome,
        String premio,
        BigDecimal valor,
        Integer total_numeros
) {
}
