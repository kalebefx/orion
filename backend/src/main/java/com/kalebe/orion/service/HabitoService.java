package com.kalebe.orion.service;

import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kalebe.orion.domain.Habito;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.HabitoRepository;

/**
 * Regras de negócio dos hábitos (RN01, RN13, RN14, RN15).
 * Em construção: por enquanto só o adicionar.
 */
@Service
@Transactional
public class HabitoService {

    private final HabitoRepository habitoRepository;

    public HabitoService(HabitoRepository habitoRepository) {
        this.habitoRepository = habitoRepository;
    }

    public Habito adicionarHabito(Usuario usuario, String nome, Set<Long> atributoIds) {
        String nomeLimpo = limparNomeHabito(nome);

        // RN13: nome único por usuário, ignorando maiúsculas e minúsculas.
        if (habitoRepository.existsByUsuarioAndNomeIgnoreCase(usuario, nomeLimpo)) {
            throw nomeDuplicado(nomeLimpo);
        }

        // RN14: o hábito nasce ativo (o padrão do campo na entidade).
        Habito habito = new Habito(usuario, nomeLimpo);

        // TODO (Kalebe): passo 3. Injetar o AtributoRepository, buscar cada id de atributoIds
        // só entre os atributos do usuário (RN01) e chamar habito.trocarAtributos(...).

        return habitoRepository.save(habito);
    }

    /** RN13: remove os espaços do começo e do fim antes de salvar (como a RN02 no atributo). */
    private String limparNomeHabito(String nome) {
        return nome.strip();
    }

    /** RN13: nome único por usuário, ignorando maiúsculas e minúsculas. */
    private RegraNegocioException nomeDuplicado(String nome) {
        return new RegraNegocioException("RN13", "Já existe um hábito chamado '" + nome + "'.");
    }
}
