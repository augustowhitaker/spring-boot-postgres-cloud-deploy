package com.example.rifas.service;

import com.example.rifas.domain.Numero;
import com.example.rifas.domain.NumeroId;
import com.example.rifas.domain.Rifa;
import com.example.rifas.domain.SorteioResultado;
import com.example.rifas.domain.StatusNumero;
import com.example.rifas.dto.AdminNumerosRequest;
import com.example.rifas.dto.GanhadorResponse;
import com.example.rifas.dto.NumeroStatusResponse;
import com.example.rifas.dto.ReservaAdminResponse;
import com.example.rifas.dto.ReservaRequest;
import com.example.rifas.dto.RifaIdRequest;
import com.example.rifas.dto.RifaResponse;
import com.example.rifas.exception.ApiException;
import com.example.rifas.repository.NumeroRepository;
import com.example.rifas.repository.RifaRepository;
import com.example.rifas.repository.SorteioResultadoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class RifaService {

    private final RifaRepository rifaRepository;
    private final NumeroRepository numeroRepository;
    private final SorteioResultadoRepository sorteioRepository;

    public RifaService(RifaRepository rifaRepository,
                       NumeroRepository numeroRepository,
                       SorteioResultadoRepository sorteioRepository) {
        this.rifaRepository = rifaRepository;
        this.numeroRepository = numeroRepository;
        this.sorteioRepository = sorteioRepository;
    }

    @Transactional(readOnly = true)
    public List<RifaResponse> listarRifas() {
        return rifaRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(r -> new RifaResponse(
                        r.getId(),
                        r.getNome(),
                        r.getPremio(),
                        r.getValor(),
                        r.getTotalNumeros()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NumeroStatusResponse> listarNumeros(Integer rifaId) {
        exigirRifaId(rifaId);
        return numeroRepository.findByIdRifaIdOrderByIdNumero(rifaId).stream()
                .map(n -> new NumeroStatusResponse(n.getId().getNumero(), n.getStatus().valor()))
                .toList();
    }

    @Transactional
    public void reservar(ReservaRequest req) {
        if (req == null) {
            throw ApiException.badRequest("Dados da reserva inválidos");
        }
        exigirRifaId(req.rifa_id());
        if (req.numeros() == null || req.numeros().isEmpty()) {
            throw ApiException.badRequest("Escolha pelo menos um número");
        }
        if (req.nome() == null || req.nome().isBlank()) {
            throw ApiException.badRequest("Informe o nome");
        }
        if (req.whatsapp() == null || req.whatsapp().isBlank()) {
            throw ApiException.badRequest("Informe o WhatsApp");
        }
        if (sorteioRepository.existsById(req.rifa_id())) {
            throw ApiException.badRequest("Esta rifa já foi sorteada. Vendas fechadas.");
        }

        Instant agora = Instant.now();
        for (Integer num : req.numeros()) {
            Numero numero = buscarNumero(req.rifa_id(), num);
            if (numero.getStatus() != StatusNumero.DISPONIVEL) {
                throw ApiException.badRequest("Número " + num + " indisponível.");
            }
        }
        for (Integer num : req.numeros()) {
            Numero numero = buscarNumero(req.rifa_id(), num);
            numero.setStatus(StatusNumero.RESERVADO);
            numero.setNome(req.nome().trim());
            numero.setWhatsapp(req.whatsapp().trim());
            numero.setReservadoEm(agora);
            numero.setCompradoEm(null);
            numeroRepository.save(numero);
        }
    }

    @Transactional(readOnly = true)
    public List<ReservaAdminResponse> listarReservas(Integer rifaId) {
        List<Numero> numeros = (rifaId == null)
                ? numeroRepository.findByStatusNot(StatusNumero.DISPONIVEL)
                : numeroRepository.findByStatusNotAndIdRifaId(StatusNumero.DISPONIVEL, rifaId);

        return numeros.stream()
                .map(n -> new ReservaAdminResponse(
                        n.getId().getRifaId(),
                        n.getId().getNumero(),
                        n.getStatus().valor(),
                        n.getNome(),
                        n.getWhatsapp()))
                .toList();
    }

    @Transactional
    public void confirmar(AdminNumerosRequest req) {
        if (req == null) {
            throw ApiException.badRequest("Dados inválidos");
        }
        exigirRifaId(req.rifa_id());
        exigirNumeros(req.numeros());
        if (sorteioRepository.existsById(req.rifa_id())) {
            throw ApiException.badRequest("Esta rifa já foi sorteada. Vendas fechadas.");
        }

        Instant agora = Instant.now();
        for (Integer num : req.numeros()) {
            Numero numero = buscarNumero(req.rifa_id(), num);
            numero.setStatus(StatusNumero.COMPRADO);
            numero.setCompradoEm(agora);
            numeroRepository.save(numero);
        }
    }

    @Transactional
    public void cancelar(AdminNumerosRequest req) {
        if (req == null) {
            throw ApiException.badRequest("Dados inválidos");
        }
        exigirRifaId(req.rifa_id());
        exigirNumeros(req.numeros());

        for (Integer num : req.numeros()) {
            Numero numero = buscarNumero(req.rifa_id(), num);
            numero.setStatus(StatusNumero.DISPONIVEL);
            numero.setNome(null);
            numero.setWhatsapp(null);
            numero.setReservadoEm(null);
            numero.setCompradoEm(null);
            numeroRepository.save(numero);
        }
    }

    @Transactional
    public Map<String, Object> sortear(RifaIdRequest req) {
        if (req == null) {
            throw ApiException.badRequest("rifa_id é obrigatório");
        }
        exigirRifaId(req.rifa_id());

        if (sorteioRepository.existsById(req.rifa_id())) {
            throw ApiException.badRequest("Já existe um ganhador para esta rifa! Limpe o sorteio anterior.");
        }

        List<Numero> comprados = numeroRepository
                .findByIdRifaIdAndStatus(req.rifa_id(), StatusNumero.COMPRADO);

        if (comprados.isEmpty()) {
            throw ApiException.badRequest("Sem números pagos nesta rifa.");
        }

        Collections.shuffle(comprados, ThreadLocalRandom.current());
        Numero ganhador = comprados.get(0);

        SorteioResultado resultado = new SorteioResultado(
                req.rifa_id(),
                ganhador.getId().getNumero(),
                ganhador.getNome(),
                ganhador.getWhatsapp(),
                Instant.now());
        sorteioRepository.save(resultado);

        return Map.of(
                "sucesso", true,
                "ganhador", Map.of(
                        "id", ganhador.getId().getNumero(),
                        "nome", ganhador.getNome() == null ? "" : ganhador.getNome(),
                        "whatsapp", ganhador.getWhatsapp() == null ? "" : ganhador.getWhatsapp()));
    }

    @Transactional
    public void limparSorteio(RifaIdRequest req) {
        if (req == null) {
            throw ApiException.badRequest("rifa_id é obrigatório");
        }
        exigirRifaId(req.rifa_id());
        if (sorteioRepository.existsById(req.rifa_id())) {
            sorteioRepository.deleteById(req.rifa_id());
        }
    }

    @Transactional(readOnly = true)
    public Object ganhador(Integer rifaId) {
        if (rifaId == null) {
            return Boolean.FALSE;
        }
        return sorteioRepository.findById(rifaId)
                .<Object>map(s -> new GanhadorResponse(
                        s.getRifaId(),
                        s.getNumero(),
                        s.getNome(),
                        s.getWhatsapp()))
                .orElse(Boolean.FALSE);
    }

    private Numero buscarNumero(Integer rifaId, Integer numero) {
        if (numero == null) {
            throw ApiException.badRequest("Número inválido");
        }
        return numeroRepository.findById(new NumeroId(rifaId, numero))
                .orElseThrow(() -> ApiException.badRequest("Número inválido: " + numero));
    }

    private void exigirRifaId(Integer rifaId) {
        if (rifaId == null) {
            throw ApiException.badRequest("rifa_id é obrigatório");
        }
    }

    private void exigirNumeros(List<Integer> numeros) {
        if (numeros == null || numeros.isEmpty()) {
            throw ApiException.badRequest("Nenhum número informado");
        }
    }
}
