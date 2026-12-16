package com.kalebe.orion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Hobby;
import com.kalebe.orion.domain.Usuario;

public interface HobbyRepository extends JpaRepository<Hobby, Long> {
    /*
     * @EntityGraph(attributePaths = "atributos"): mesmo motivo do HabitoRepository.
     * Evita o N+1 e a LazyInitializationException no HobbyResponse.de().
     */

    /** RN01: só os hobbies do usuário, na ordem de criação. */
    @EntityGraph(attributePaths = "atributos")
    List<Hobby> findByUsuarioOrderByIdAsc(Usuario usuario);

    /** RN01: só os hobbies do usuário, filtrados por ativo (GET /hobbies?ativo=). */
    @EntityGraph(attributePaths = "atributos")
    List<Hobby> findByUsuarioAndAtivoOrderByIdAsc(Usuario usuario, boolean ativo);

    /** RN01: acha o hobby só se ele for do usuário. */
    @EntityGraph(attributePaths = "atributos")
    Optional<Hobby> findByIdAndUsuario(Long id, Usuario usuario);

    /** RN13: já existe um hobby com este nome, ignorando maiúsculas? (criar) */
    boolean existsByUsuarioAndNomeIgnoreCase(Usuario usuario, String nome);

    /** RN13: o mesmo, sem contar o próprio hobby (editar). */
    boolean existsByUsuarioAndNomeIgnoreCaseAndIdNot(Usuario usuario, String nome, Long id);

    /** RN12: quantos hobbies usam este atributo (contagem do GET /atributos/{id}). */
    long countByAtributosContaining(Atributo atributo);
}
