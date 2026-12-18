package com.example.rifas.repository;

import com.example.rifas.domain.Numero;
import com.example.rifas.domain.NumeroId;
import com.example.rifas.domain.StatusNumero;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NumeroRepository extends JpaRepository<Numero, NumeroId> {

    List<Numero> findByIdRifaIdOrderByIdNumero(Integer rifaId);

    List<Numero> findByIdRifaIdAndStatus(Integer rifaId, StatusNumero status);

    List<Numero> findByStatusNot(StatusNumero status);

    List<Numero> findByStatusNotAndIdRifaId(StatusNumero status, Integer rifaId);
}
