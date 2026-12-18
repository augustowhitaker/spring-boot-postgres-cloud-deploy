package com.example.rifas.dto;

import java.util.List;

public record AdminNumerosRequest(
        Integer rifa_id,
        List<Integer> numeros
) {
}
