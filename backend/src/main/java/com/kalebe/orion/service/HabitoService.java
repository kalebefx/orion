package com.kalebe.orion.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Habito;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.RecursoNaoEncontradoException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.AtributoRepository;
import com.kalebe.orion.repository.HabitoRepository;

/**
 * Regras de negócio dos hábitos (RN01, RN13, RN14, RN15).
 * Em construção: por enquanto só o adicionar.
 */
@Service
@Transactional
public class HabitoService {

    private final AtributoRepository atributoRepository;
    private final HabitoRepository habitoRepository;

    public HabitoService(HabitoRepository habitoRepository, AtributoRepository atributoRepository) {
        this.habitoRepository = habitoRepository;
        this.atributoRepository = atributoRepository;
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

    private String limparNomeHabito(String nome) {
        return nome.strip();
    }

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
    public Habito buscarHabitosPorId(Long id, Usuario usuario) {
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

        return habito;

    }

    private Habito buscarDoUsuario(Long id, Usuario usuario) {
        return habitoRepository.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Habito não encontrado."));
    }

    public void excluirHabito(Long id, Usuario usuario) {
        Habito habito = buscarDoUsuario(id, usuario);
        habitoRepository.delete(habito);
    }

    public Habito alterarAtivo(Long id, Usuario usuario, boolean ativo) {
        Habito habito = buscarDoUsuario(id, usuario);
        habito.setAtivo(ativo);

        return habito;
    }

}
