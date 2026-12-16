package com.kalebe.orion.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.RecursoNaoEncontradoException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.AtributoRepository;
import com.kalebe.orion.repository.HabitoRepository;
import com.kalebe.orion.repository.HobbyRepository;

/**
 * Testes de unidade do AtributoService: o repository é um mock (falso),
 * então o teste não usa banco e confere só as regras de negócio.
 */
@ExtendWith(MockitoExtension.class)
class AtributoServiceTest {

    @Mock
    private AtributoRepository atributoRepository;

    @Mock
    private HabitoRepository habitoRepository;

    @Mock
    private HobbyRepository hobbyRepository;

    @InjectMocks
    private AtributoService atributoService;

    private final Usuario usuario = new Usuario("Kalebe", "kalebe@orion.local", "hash");

    /** Faz o save() do mock devolver o próprio atributo que recebeu. */
    private void saveDevolveOProprioAtributo() {
        when(atributoRepository.save(any(Atributo.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    // ---------- RN02: espaços no começo e no fim ----------

    @Test
    void deveRemoverEspacosDoComecoEDoFimDoNome_RN02() {
        saveDevolveOProprioAtributo();

        Atributo atributo = atributoService.adicionarAtributo(usuario, "  Saúde  ", "#2A9468", null);

        assertThat(atributo.getNome()).isEqualTo("Saúde");
    }

    // ---------- RN03: nome único por usuário ----------

    @Test
    void deveRecusarNomeDuplicadoAoCriar_RN03() {
        when(atributoRepository.existsByUsuarioAndNomeIgnoreCase(usuario, "saúde")).thenReturn(true);

        assertThatThrownBy(() -> atributoService.adicionarAtributo(usuario, "saúde", null, null))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("regra").isEqualTo("RN03");
        verify(atributoRepository, never()).save(any());
    }

    @Test
    void deveRecusarNomeDeOutroAtributoAoEditar_RN03() {
        Atributo atributo = new Atributo(usuario, "Saúde", "#2A9468", null);
        when(atributoRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(atributo));
        when(atributoRepository.existsByUsuarioAndNomeIgnoreCaseAndIdNot(usuario, "Social", 1L)).thenReturn(true);

        assertThatThrownBy(() -> atributoService.editarAtributo(1L, usuario, "Social", null, null))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("regra").isEqualTo("RN03");
        assertThat(atributo.getNome()).isEqualTo("Saúde");
    }

    @Test
    void devePermitirManterOProprioNomeAoEditar_RN03() {
        Atributo atributo = new Atributo(usuario, "Saúde", "#2A9468", null);
        when(atributoRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(atributo));
        when(atributoRepository.existsByUsuarioAndNomeIgnoreCaseAndIdNot(usuario, "Saúde", 1L)).thenReturn(false);

        Atributo editado = atributoService.editarAtributo(1L, usuario, "Saúde", null, new BigDecimal("5"));

        assertThat(editado.getMetaHorasSemanais()).isEqualByComparingTo("5");
    }

    // ---------- RN10: cor padrão da paleta ----------

    @Test
    void deveUsarAProximaCorDaPaletaQuandoACorNaoForInformada_RN10() {
        saveDevolveOProprioAtributo();
        when(atributoRepository.countByUsuario(usuario)).thenReturn(2L);

        Atributo atributo = atributoService.adicionarAtributo(usuario, "Social", null, null);

        assertThat(atributo.getCor()).isEqualTo(AtributoService.PALETA.get(2));
    }

    @Test
    void deveVoltarAoInicioDaPaletaDepoisDaUltimaCor_RN10() {
        saveDevolveOProprioAtributo();
        when(atributoRepository.countByUsuario(usuario)).thenReturn((long) AtributoService.PALETA.size());

        Atributo atributo = atributoService.adicionarAtributo(usuario, "Nono", null, null);

        assertThat(atributo.getCor()).isEqualTo(AtributoService.PALETA.get(0));
    }

    @Test
    void deveManterACorAtualAoEditarSemCor_RN10() {
        Atributo atributo = new Atributo(usuario, "Saúde", "#2A9468", null);
        when(atributoRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(atributo));

        atributoService.editarAtributo(1L, usuario, "Saúde", null, null);

        assertThat(atributo.getCor()).isEqualTo("#2A9468");
    }

    // ---------- RN01: recurso de outro usuário responde 404 ----------

    @Test
    void deveTratarAtributoDeOutroUsuarioComoInexistente_RN01() {
        when(atributoRepository.findByIdAndUsuario(99L, usuario)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> atributoService.buscarAtributoPorId(99L, usuario))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> atributoService.editarAtributo(99L, usuario, "X", null, null))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> atributoService.excluirAtributo(99L, usuario))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verify(atributoRepository, never()).delete(any());
    }

    // ---------- RN12: excluir é sempre permitido ----------

    @Test
    void deveExcluirOAtributo_RN12() {
        Atributo atributo = new Atributo(usuario, "Saúde", "#2A9468", null);
        when(atributoRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(atributo));

        atributoService.excluirAtributo(1L, usuario);

        verify(atributoRepository).delete(atributo);
    }
}
