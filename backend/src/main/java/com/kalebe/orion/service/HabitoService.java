package com.kalebe.orion.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Habito;
import com.kalebe.orion.domain.Hobby;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.RecursoNaoEncontradoException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.AtributoRepository;
import com.kalebe.orion.repository.HabitoRepository;
import com.kalebe.orion.repository.HobbyRepository;

/**
 * Regras de negócio dos hábitos (RN01, RN13, RN14, RN15, RN17).
 * O formato dos campos já chega validado pelo HabitoRequest.
 */
@Service
@Transactional
public class HabitoService {

    private final AtributoRepository atributoRepository;
    private final HabitoRepository habitoRepository;
    private final HobbyRepository hobbyRepository;

    public HabitoService(HabitoRepository habitoRepository, AtributoRepository atributoRepository,
            HobbyRepository hobbyRepository) {
        this.habitoRepository = habitoRepository;
        this.atributoRepository = atributoRepository;
        this.hobbyRepository = hobbyRepository;
    }

    public Habito adicionarHabito(Usuario usuario, String nome, Set<Long> atributoIds) {
        String nomeLimpo = limparNomeHabito(nome);

        if (habitoRepository.existsByUsuarioAndNomeIgnoreCase(usuario, nomeLimpo)) {
            throw nomeDuplicado(nomeLimpo);
        }

        Habito habito = new Habito(usuario, nomeLimpo);

        habito.trocarAtributos(buscarAtributosDoUsuario(atributoIds, usuario));

        return habitoRepository.save(habito);
    }

    /**
     * RN17: cria um hábito a partir de um hobby. O hábito nasce com uma cópia dos
     * atributos do hobby (editar um depois não muda o outro) e guarda o hobby de origem.
     * Um hobby pode originar vários hábitos, mas hobby desativado não origina (RN15).
     */
    public Habito criarAPartirDoHobby(Long hobbyId, Usuario usuario, String nome) {
        Hobby hobby = hobbyRepository.findByIdAndUsuario(hobbyId, usuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Hobby não encontrado."));

        if (!hobby.isAtivo()) {
            throw new RegraNegocioException("RN15", "Hobby desativado não pode originar hábitos.");
        }

        String nomeLimpo = limparNomeHabito(nome);

        if (habitoRepository.existsByUsuarioAndNomeIgnoreCase(usuario, nomeLimpo)) {
            throw nomeDuplicado(nomeLimpo);
        }

        Habito habito = new Habito(usuario, nomeLimpo);
        // trocarAtributos copia os itens para o Set do próprio hábito: é uma cópia, não o mesmo Set.
        habito.trocarAtributos(hobby.getAtributos());
        habito.setHobbyOrigem(hobby);

        return habitoRepository.save(habito);
    }

    /** RN13: remove os espaços do começo e do fim antes de salvar. */
    private String limparNomeHabito(String nome) {
        return nome.strip();
    }

    /** RN13: nome único por usuário, ignorando maiúsculas e minúsculas. */
    private RegraNegocioException nomeDuplicado(String nome) {
        return new RegraNegocioException("RN13", "Já existe um hábito chamado '" + nome + "'.");
    }

    /**
     * RN01: transforma os ids em atributos, só entre os do usuário. Id de outro
     * usuário → 404.
     */
    private Set<Atributo> buscarAtributosDoUsuario(Set<Long> ids, Usuario usuario) {
        Set<Atributo> atributos = new HashSet<>();

        for (Long id : ids) {
            Atributo atributo = atributoRepository.findByIdAndUsuario(id, usuario)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Atributo não encontrado."));
            atributos.add(atributo);
        }

        return atributos;
    }

    @Transactional(readOnly = true)
    public List<Habito> listarHabitos(Usuario usuario, Boolean ativo) {
        if (ativo == null) {
            return habitoRepository.findByUsuarioOrderByIdAsc(usuario);
        }
        return habitoRepository.findByUsuarioAndAtivoOrderByIdAsc(usuario, ativo);
    }

    @Transactional(readOnly = true)
    public Habito buscarHabitoPorId(Long id, Usuario usuario) {
        return buscarDoUsuario(id, usuario);
    }

    public Habito editarHabito(Long id, Usuario usuario, String nome, Set<Long> atributoIds) {
        Habito habito = buscarDoUsuario(id, usuario);
        String nomeLimpo = limparNomeHabito(nome);
        Set<Atributo> atributos = buscarAtributosDoUsuario(atributoIds, usuario);

        if (habitoRepository.existsByUsuarioAndNomeIgnoreCaseAndIdNot(usuario, nomeLimpo, id)) {
            throw nomeDuplicado(nomeLimpo);
        }

        habito.setNome(nomeLimpo);
        habito.trocarAtributos(atributos);

        // Sem save(): dentro do @Transactional, o Hibernate grava sozinho o que mudou (dirty checking).
        return habito;
    }

    /** RN01: busca o hábito só entre os do usuário. De outro usuário → 404. */
    private Habito buscarDoUsuario(Long id, Usuario usuario) {
        return habitoRepository.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Hábito não encontrado."));
    }

    /** RN16: os blocos que usavam o hábito perdem só o vínculo (entra com os blocos, na S08). */
    public void excluirHabito(Long id, Usuario usuario) {
        Habito habito = buscarDoUsuario(id, usuario);
        habitoRepository.delete(habito);
    }

    /** RN15: hábito desativado sai da lista de novos blocos, mas continua existindo. */
    public Habito alterarAtivo(Long id, Usuario usuario, boolean ativo) {
        Habito habito = buscarDoUsuario(id, usuario);
        habito.setAtivo(ativo);

        return habito;
    }

}
