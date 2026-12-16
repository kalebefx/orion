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

@Service
@Transactional
public class HobbyService {

    private final AtributoRepository atributoRepository;
    private final HobbyRepository hobbyRepository;

    public HobbyService(HobbyRepository hobbyRepository, AtributoRepository atributoRepository) {
        this.hobbyRepository = hobbyRepository;
        this.atributoRepository = atributoRepository;
    }

    public Hobby adicionarHobby(Usuario usuario, String nome, Set<Long> atributosIds) {
        String nomeLimpo = limparNomeHobby(nome);

        if (hobbyRepository.existsByUsuarioAndNomeIgnoreCase(usuario, nomeLimpo)) {
            throw nomeDuplicado(nomeLimpo);
        }

        Hobby hobby = new Hobby(usuario, nomeLimpo);

        hobby.trocarAtributos(buscarAtributosDoUsuario(atributosIds, usuario));

        return hobbyRepository.save(hobby);
    }

    private String limparNomeHobby(String nome) {
        return nome.strip();
    }

    private RegraNegocioException nomeDuplicado(String nome) {
        return new RegraNegocioException("RN13", "Já existe um hobby chamado '" + nome + "'.");
    }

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

        return hobby;

    }

    private Hobby buscarDoUsuario(Long id, Usuario usuario) {
        return hobbyRepository.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Hobby não encontrado."));
    }

    public void excluirHobby(Long id, Usuario usuario) {
        Hobby hobby = buscarDoUsuario(id, usuario);
        hobbyRepository.delete(hobby);
    }

    public Hobby alterarAtivo(Long id, Usuario usuario, boolean ativo) {
        Hobby hobby = buscarDoUsuario(id, usuario);
        hobby.setAtivo(ativo);

        return hobby;
    }

}
