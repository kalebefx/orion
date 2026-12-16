package com.kalebe.orion.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Hobby;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.RecursoNaoEncontradoException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.AtributoRepository;
import com.kalebe.orion.repository.HobbyRepository;

/**
 * Regras de negócio dos hobbies (RN01, RN13, RN14, RN15, RN17).
 * Mesmo desenho do HabitoService. Criar um hábito a partir do hobby (RN17) fica no
 * HabitoService, porque o resultado é um hábito e usa as regras de hábito (RN13).
 */
@Service
@Transactional
public class HobbyService {

    private final AtributoRepository atributoRepository;
    private final HobbyRepository hobbyRepository;

    public HobbyService(HobbyRepository hobbyRepository, AtributoRepository atributoRepository) {
        this.hobbyRepository = hobbyRepository;
        this.atributoRepository = atributoRepository;
    }

    public Hobby adicionarHobby(Usuario usuario, String nome, Set<Long> atributoIds) {
        String nomeLimpo = limparNomeHobby(nome);

        if (hobbyRepository.existsByUsuarioAndNomeIgnoreCase(usuario, nomeLimpo)) {
            throw nomeDuplicado(nomeLimpo);
        }

        Hobby hobby = new Hobby(usuario, nomeLimpo);

        hobby.trocarAtributos(buscarAtributosDoUsuario(atributoIds, usuario));

        return hobbyRepository.save(hobby);
    }

    /** RN13: remove os espaços do começo e do fim antes de salvar. */
    private String limparNomeHobby(String nome) {
        return nome.strip();
    }

    /** RN13: nome único por usuário, ignorando maiúsculas e minúsculas. */
    private RegraNegocioException nomeDuplicado(String nome) {
        return new RegraNegocioException("RN13", "Já existe um hobby chamado '" + nome + "'.");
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
    public List<Hobby> listarHobbies(Usuario usuario, Boolean ativo) {
        if (ativo == null) {
            return hobbyRepository.findByUsuarioOrderByIdAsc(usuario);
        }

        return hobbyRepository.findByUsuarioAndAtivoOrderByIdAsc(usuario, ativo);
    }

    @Transactional(readOnly = true)
    public Hobby buscarHobbyPorId(Long id, Usuario usuario) {
        return buscarDoUsuario(id, usuario);
    }

    public Hobby editarHobby(Long id, Usuario usuario, String nome, Set<Long> atributoIds) {
        Hobby hobby = buscarDoUsuario(id, usuario);
        String nomeLimpo = limparNomeHobby(nome);
        Set<Atributo> atributos = buscarAtributosDoUsuario(atributoIds, usuario);

        if (hobbyRepository.existsByUsuarioAndNomeIgnoreCaseAndIdNot(usuario, nomeLimpo, id)) {
            throw nomeDuplicado(nomeLimpo);
        }

        hobby.setNome(nomeLimpo);
        hobby.trocarAtributos(atributos);

        // Sem save(): dentro do @Transactional, o Hibernate grava sozinho o que mudou (dirty checking).
        return hobby;
    }

    /** RN01: busca o hobby só entre os do usuário. De outro usuário → 404. */
    private Hobby buscarDoUsuario(Long id, Usuario usuario) {
        return hobbyRepository.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Hobby não encontrado."));
    }

    /** RN17: os hábitos que vieram deste hobby continuam e só perdem a origem (ON DELETE SET NULL). */
    public void excluirHobby(Long id, Usuario usuario) {
        Hobby hobby = buscarDoUsuario(id, usuario);
        hobbyRepository.delete(hobby);
    }

    /** RN15: hobby desativado não pode originar hábitos novos. */
    public Hobby alterarAtivo(Long id, Usuario usuario, boolean ativo) {
        Hobby hobby = buscarDoUsuario(id, usuario);
        hobby.setAtivo(ativo);

        return hobby;
    }

}
