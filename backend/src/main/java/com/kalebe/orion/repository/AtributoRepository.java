package com.kalebe.orion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Usuario;

public interface AtributoRepository extends JpaRepository<Atributo, Long> {

    /** RN01: só os atributos do usuário, na ordem em que foram criados. */
    List<Atributo> findByUsuarioOrderByIdAsc(Usuario usuario);

    /** RN01: acha o atributo só se ele for do usuário. */
    Optional<Atributo> findByIdAndUsuario(Long id, Usuario usuario);

    /** RN03: já existe um atributo com este nome, ignorando maiúsculas? (criar) */
    boolean existsByUsuarioAndNomeIgnoreCase(Usuario usuario, String nome);

    /** RN03: o mesmo, sem contar o próprio atributo (editar). */
    boolean existsByUsuarioAndNomeIgnoreCaseAndIdNot(Usuario usuario, String nome, Long id);

    /** RN10: quantos atributos o usuário tem, para escolher a próxima cor da paleta. */
    long countByUsuario(Usuario usuario);
}
