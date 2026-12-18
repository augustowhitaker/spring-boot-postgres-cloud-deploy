package com.example.rifas.web;

import com.example.rifas.dto.AdminNumerosRequest;
import com.example.rifas.dto.ReservaAdminResponse;
import com.example.rifas.dto.RifaIdRequest;
import com.example.rifas.service.RifaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final RifaService rifaService;

    public AdminApiController(RifaService rifaService) {
        this.rifaService = rifaService;
    }

    @GetMapping("/reservas")
    public List<ReservaAdminResponse> reservas(
            @RequestParam(name = "rifa_id", required = false) Integer rifaId) {
        return rifaService.listarReservas(rifaId);
    }

    @PostMapping("/confirmar")
    public Map<String, Object> confirmar(@RequestBody AdminNumerosRequest req) {
        rifaService.confirmar(req);
        return Map.of("sucesso", true);
    }

    @PostMapping("/cancelar")
    public Map<String, Object> cancelar(@RequestBody AdminNumerosRequest req) {
        rifaService.cancelar(req);
        return Map.of("sucesso", true);
    }

    @PostMapping("/sortear")
    public Map<String, Object> sortear(@RequestBody RifaIdRequest req) {
        return rifaService.sortear(req);
    }

    @PostMapping("/limpar-sorteio")
    public Map<String, Object> limparSorteio(@RequestBody RifaIdRequest req) {
        rifaService.limparSorteio(req);
        return Map.of("sucesso", true);
    }
}
