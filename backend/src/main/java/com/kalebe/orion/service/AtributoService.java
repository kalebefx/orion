package com.kalebe.orion.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.RecursoNaoEncontradoException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.AtributoRepository;
import com.kalebe.orion.repository.HabitoRepository;
import com.kalebe.orion.repository.HobbyRepository;

/**
 * Regras de negócio dos atributos (RN01, RN02, RN03, RN10, RN12).
 * O formato dos campos (RN09, RN10, RN11) já chega validado pelo AtributoRequest.
 */
@Service
@Transactional
public class AtributoService {

    /** RN10: paleta padrão dos atributos, a mesma dos protótipos (prototipos/atributos.html). */
    static final List<String> PALETA = List.of(
            "#2A9468", "#3D6DB3", "#D9822B", "#C2416F",
            "#7B5CC4", "#1F8A9E", "#8A6D3B", "#5B6B7F");

    private final AtributoRepository atributoRepository;
    private final HabitoRepository habitoRepository;
    private final HobbyRepository hobbyRepository;

    public AtributoService(AtributoRepository atributoRepository, HabitoRepository habitoRepository,
            HobbyRepository hobbyRepository) {
        this.atributoRepository = atributoRepository;
        this.habitoRepository = habitoRepository;
        this.hobbyRepository = hobbyRepository;
    }

    public Atributo adicionarAtributo(Usuario usuario, String nome, String cor, BigDecimal metaHorasSemanais) {
        String nomeLimpo = limparNome(nome);

        /* RN03: se já existe um atributo com o mesmo nome, que pertence àquele usuário específico */
        if (atributoRepository.existsByUsuarioAndNomeIgnoreCase(usuario, nomeLimpo)) {
            throw nomeDuplicado(nomeLimpo);
        }

        String corFinal = cor != null ? cor.toUpperCase() : proximaCorDaPaleta(usuario);

        Atributo atributo = new Atributo(usuario, nomeLimpo, corFinal, metaHorasSemanais);
        return atributoRepository.save(atributo);
    }

    /** RN01: lista só os atributos do próprio usuário. */
    @Transactional(readOnly = true)
    public List<Atributo> listarAtributos(Usuario usuario) {
        return atributoRepository.findByUsuarioOrderByIdAsc(usuario);
    }

    @Transactional(readOnly = true)
    public Atributo buscarAtributoPorId(Long id, Usuario usuario) {
        return buscarDoUsuario(id, usuario);
    }

    /** RN12: quantos hábitos perdem o vínculo se o atributo for excluído. */
    @Transactional(readOnly = true)
    public long contarHabitosVinculados(Atributo atributo) {
        return habitoRepository.countByAtributosContaining(atributo);
    }

    /** RN12: quantos hobbies perdem o vínculo se o atributo for excluído. */
    @Transactional(readOnly = true)
    public long contarHobbiesVinculados(Atributo atributo) {
        return hobbyRepository.countByAtributosContaining(atributo);
    }

    public Atributo editarAtributo(Long id, Usuario usuario, String nome, String cor, BigDecimal metaHorasSemanais) {
        Atributo atributo = buscarDoUsuario(id, usuario);
        String nomeLimpo = limparNome(nome);

        // RN03: pode manter o próprio nome, mas não pegar o de outro atributo.
        if (atributoRepository.existsByUsuarioAndNomeIgnoreCaseAndIdNot(usuario, nomeLimpo, id)) {
            throw nomeDuplicado(nomeLimpo);
        }

        atributo.setNome(nomeLimpo);
        // RN10: na edição, sem cor informada, a cor atual é mantida.
        if (cor != null) {
            atributo.setCor(cor.toUpperCase());
        }
        atributo.setMetaHorasSemanais(metaHorasSemanais);

        // Sem save(): dentro do @Transactional, o Hibernate grava sozinho o que mudou (dirty checking).
        return atributo;
    }

    /**
     * RN12: excluir é sempre permitido. Os vínculos com hábitos, hobbies e blocos
     * são removidos pelo banco (ON DELETE CASCADE nas tabelas de ligação, S06–S08).
     */
    public void excluirAtributo(Long id, Usuario usuario) {
        Atributo atributo = buscarDoUsuario(id, usuario);
        atributoRepository.delete(atributo);
    }

    /**
     * RN01: busca o atributo só entre os do usuário. Se não existe ou é de outro
     * usuário, responde 404, como se ele não existisse.
     */
    private Atributo buscarDoUsuario(Long id, Usuario usuario) {
        return atributoRepository.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atributo não encontrado."));
    }

    /** RN02: remove os espaços do começo e do fim antes de salvar. */
    private String limparNome(String nome) {
        return nome.strip();
    }

    /** RN10: sem cor informada, usa a próxima cor da paleta (volta ao início depois da última). */
    private String proximaCorDaPaleta(Usuario usuario) {
        long quantidade = atributoRepository.countByUsuario(usuario);
        return PALETA.get((int) (quantidade % PALETA.size()));
    }

    /** RN03: nome único por usuário, ignorando maiúsculas e minúsculas. */
    private RegraNegocioException nomeDuplicado(String nome) {
        return new RegraNegocioException("RN03", "Já existe um atributo chamado '" + nome + "'.");
    }
}
