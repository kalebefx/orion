package com.kalebe.orion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kalebe.orion.domain.Habito;
import com.kalebe.orion.domain.Usuario;

public interface HabitoRepository extends JpaRepository<Habito, Long> {
    /** RN01: só os hábitos do usuário, na ordem de criação. */
    List<Habito> findByUsuarioOrderByIdAsc(Usuario usuario);

    /** RN01: acha o hábito só se ele for do usuário. */
    Optional<Habito> findByIdAndUsuario(Long id, Usuario usuario);

}
