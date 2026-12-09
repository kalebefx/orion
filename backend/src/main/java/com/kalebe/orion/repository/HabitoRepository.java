package com.kalebe.orion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kalebe.orion.domain.Habito;
import com.kalebe.orion.domain.Usuario;

public interface HabitoRepository extends JpaRepository<Habito, Long> {
    /** RN01: só os hábitos do usuário, na ordem de criação. */
    List<Habito> findByUsuarioOrderByIdAsc(Usuario usuario);

    /** RN01: só os hábitos do usuário, filtrados por ativo (GET /habitos?ativo=). */
    List<Habito> findByUsuarioAndAtivoOrderByIdAsc(Usuario usuario, boolean ativo);

    /** RN01: acha o hábito só se ele for do usuário. */
    Optional<Habito> findByIdAndUsuario(Long id, Usuario usuario);

    /** RN13: já existe um hábito com este nome, ignorando maiúsculas? (criar) */
    boolean existsByUsuarioAndNomeIgnoreCase(Usuario usuario, String nome);

    /** RN13: o mesmo, sem contar o próprio hábito (editar). */
    boolean existsByUsuarioAndNomeIgnoreCaseAndIdNot(Usuario usuario, String nome, Long id);
}
