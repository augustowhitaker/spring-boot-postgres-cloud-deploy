package com.example.rifas.config;

import com.example.rifas.domain.Numero;
import com.example.rifas.domain.NumeroId;
import com.example.rifas.domain.Rifa;
import com.example.rifas.domain.StatusNumero;
import com.example.rifas.repository.NumeroRepository;
import com.example.rifas.repository.RifaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RifaRepository rifaRepository;
    private final NumeroRepository numeroRepository;

    public DataSeeder(RifaRepository rifaRepository, NumeroRepository numeroRepository) {
        this.rifaRepository = rifaRepository;
        this.numeroRepository = numeroRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (rifaRepository.count() > 0) {
            return;
        }

        rifaRepository.save(new Rifa(1, "Airfryer", "Airfryer", new BigDecimal("5.00"), 50));
        rifaRepository.save(new Rifa(2, "Secador", "Secador Profissional", new BigDecimal("5.00"), 50));

        List<Numero> numeros = new ArrayList<>();
        for (int rifa = 1; rifa <= 2; rifa++) {
            for (int n = 1; n <= 50; n++) {
                numeros.add(new Numero(new NumeroId(rifa, n), StatusNumero.DISPONIVEL));
            }
        }
        numeroRepository.saveAll(numeros);
    }
}
