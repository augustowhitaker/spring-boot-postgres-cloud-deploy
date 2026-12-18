package com.example.rifas;

import com.example.rifas.dto.AdminNumerosRequest;
import com.example.rifas.dto.NumeroStatusResponse;
import com.example.rifas.dto.ReservaRequest;
import com.example.rifas.dto.RifaIdRequest;
import com.example.rifas.exception.ApiException;
import com.example.rifas.service.RifaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class RifasApplicationTests {

    @Autowired
    private RifaService rifaService;

    @Test
    void sementeCarregada() {
        assertEquals(2, rifaService.listarRifas().size());
        assertEquals(50, rifaService.listarNumeros(1).size());
    }

    @Test
    void fluxoReservaConfirmaESorteia() {
        assertEquals(50, rifaService.listarNumeros(1).size());
        assertFalse(ganhadorExiste(1));

        rifaService.reservar(new ReservaRequest(1, List.of(10, 11, 12), "Maria", "11999999999"));

        List<NumeroStatusResponse> numeros = rifaService.listarNumeros(1);
        long reservados = numeros.stream()
                .filter(n -> List.of(10, 11, 12).contains(n.id()) && "reservado".equals(n.status()))
                .count();
        assertEquals(3, reservados);

        assertThrows(ApiException.class, () ->
                rifaService.reservar(new ReservaRequest(1, List.of(10), "Joao", "11888888888")));

        rifaService.confirmar(new AdminNumerosRequest(1, List.of(10, 11, 12)));

        Object resultado = rifaService.sortear(new RifaIdRequest(1));
        assertTrue(resultado.toString().contains("ganhador"));
        assertFalse(!ganhadorExiste(1));

        assertThrows(ApiException.class, () ->
                rifaService.sortear(new RifaIdRequest(1)));
    }

    private boolean ganhadorExiste(Integer rifaId) {
        Object g = rifaService.ganhador(rifaId);
        return g instanceof com.example.rifas.dto.GanhadorResponse;
    }
}
