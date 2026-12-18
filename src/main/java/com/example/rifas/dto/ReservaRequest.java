package com.example.rifas.dto;

import java.util.List;

public record ReservaRequest(
        Integer rifa_id,
        List<Integer> numeros,
        String nome,
        String whatsapp
) {
}
