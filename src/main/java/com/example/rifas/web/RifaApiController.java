package com.example.rifas.web;

import com.example.rifas.dto.NumeroStatusResponse;
import com.example.rifas.dto.ReservaRequest;
import com.example.rifas.dto.RifaResponse;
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
@RequestMapping("/api")
public class RifaApiController {

    private final RifaService rifaService;

    public RifaApiController(RifaService rifaService) {
        this.rifaService = rifaService;
    }

    @GetMapping("/rifas")
    public List<RifaResponse> rifas() {
        return rifaService.listarRifas();
    }

    @GetMapping("/numeros")
    public List<NumeroStatusResponse> numeros(
            @RequestParam(name = "rifa_id", required = false) Integer rifaId) {
        return rifaService.listarNumeros(rifaId);
    }

    @PostMapping("/reservar")
    public Map<String, Object> reservar(@RequestBody ReservaRequest req) {
        rifaService.reservar(req);
        return Map.of("sucesso", true);
    }

    @GetMapping("/ganhador")
    public Object ganhador(
            @RequestParam(name = "rifa_id", required = false) Integer rifaId) {
        return rifaService.ganhador(rifaId);
    }
}
