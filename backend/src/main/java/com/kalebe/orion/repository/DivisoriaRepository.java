package com.kalebe.orion.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kalebe.orion.domain.Caderno;
import com.kalebe.orion.domain.Divisoria;

public interface DivisoriaRepository extends JpaRepository<Divisoria, Long> {

    List<Divisoria> findByCadernoOrderByPosicaoAsc(Caderno caderno);
}
