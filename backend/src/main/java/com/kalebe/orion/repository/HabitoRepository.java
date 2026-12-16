package com.kalebe.orion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Habito;
import com.kalebe.orion.domain.Usuario;

public interface HabitoRepository extends JpaRepository<Habito, Long> {
    /*
     * @EntityGraph: traz os atributos e o hobby de origem na mesma consulta (JOIN).
     * Evita o N+1 e a LazyInitializationException no HabitoResponse.de(), que roda no
     * controller, fora da transação (open-in-view desligado).
     */

    /** RN01: só os hábitos do usuário, na ordem de criação. */
    @EntityGraph(attributePaths = { "atributos", "hobbyOrigem" })
    List<Habito> findByUsuarioOrderByIdAsc(Usuario usuario);

    /** RN01: só os hábitos do usuário, filtrados por ativo (GET /habitos?ativo=). */
    @EntityGraph(attributePaths = { "atributos", "hobbyOrigem" })
    List<Habito> findByUsuarioAndAtivoOrderByIdAsc(Usuario usuario, boolean ativo);

    /** RN01: acha o hábito só se ele for do usuário. */
    @EntityGraph(attributePaths = { "atributos", "hobbyOrigem" })
    Optional<Habito> findByIdAndUsuario(Long id, Usuario usuario);

    /** RN13: já existe um hábito com este nome, ignorando maiúsculas? (criar) */
    boolean existsByUsuarioAndNomeIgnoreCase(Usuario usuario, String nome);

    /** RN13: o mesmo, sem contar o próprio hábito (editar). */
    boolean existsByUsuarioAndNomeIgnoreCaseAndIdNot(Usuario usuario, String nome, Long id);

    /** RN12: quantos hábitos usam este atributo (contagem do GET /atributos/{id}). */
    long countByAtributosContaining(Atributo atributo);
}
