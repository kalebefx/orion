package com.kalebe.orion.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kalebe.orion.domain.Caderno;
import com.kalebe.orion.domain.Usuario;

public interface CadernoRepository extends JpaRepository<Caderno, Long> {

    Optional<Caderno> findByUsuario(Usuario usuario);
}
