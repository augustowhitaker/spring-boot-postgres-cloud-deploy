package com.example.rifas.dto;

public record ReservaAdminResponse(
        Integer rifa_id,
        Integer id,
        String status,
        String nome,
        String whatsapp
) {
}
