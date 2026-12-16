package com.kalebe.orion.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
 * Testes de unidade do HabitoService: os repositories são mocks (falsos),
 * então o teste não usa banco e confere só as regras de negócio.
 */
@ExtendWith(MockitoExtension.class)
class HabitoServiceTest {

    @Mock
    private HabitoRepository habitoRepository;

    @Mock
    private AtributoRepository atributoRepository;

    @Mock
    private HobbyRepository hobbyRepository;

    @InjectMocks
    private HabitoService habitoService;

    private final Usuario usuario = new Usuario("Kalebe", "kalebe@orion.local", "hash");

    private final Atributo saude = new Atributo(usuario, "Saúde", "#2A9468", null);

    /** Faz o save() do mock devolver o próprio hábito que recebeu. */
    private void saveDevolveOProprioHabito() {
        when(habitoRepository.save(any(Habito.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    // ---------- RN13: nome ----------

    @Test
    void deveRemoverEspacosDoComecoEDoFimDoNome_RN13() {
        saveDevolveOProprioHabito();

        Habito habito = habitoService.adicionarHabito(usuario, "  Ler 20 páginas  ", Set.of());

        assertThat(habito.getNome()).isEqualTo("Ler 20 páginas");
    }

    @Test
    void deveRecusarNomeDuplicadoAoCriar_RN13() {
        when(habitoRepository.existsByUsuarioAndNomeIgnoreCase(usuario, "ler 20 páginas")).thenReturn(true);

        assertThatThrownBy(() -> habitoService.adicionarHabito(usuario, "ler 20 páginas", Set.of()))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("regra").isEqualTo("RN13");
        verify(habitoRepository, never()).save(any());
    }

    @Test
    void deveRecusarNomeDeOutroHabitoAoEditar_RN13() {
        Habito habito = new Habito(usuario, "Ler");
        when(habitoRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(habito));
        when(habitoRepository.existsByUsuarioAndNomeIgnoreCaseAndIdNot(usuario, "Correr", 1L)).thenReturn(true);

        assertThatThrownBy(() -> habitoService.editarHabito(1L, usuario, "Correr", Set.of()))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("regra").isEqualTo("RN13");
        assertThat(habito.getNome()).isEqualTo("Ler");
    }

    @Test
    void devePermitirManterOProprioNomeAoEditar_RN13() {
        Habito habito = new Habito(usuario, "Ler");
        when(habitoRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(habito));
        when(habitoRepository.existsByUsuarioAndNomeIgnoreCaseAndIdNot(usuario, "Ler", 1L)).thenReturn(false);

        Habito editado = habitoService.editarHabito(1L, usuario, "Ler", Set.of());

        assertThat(editado.getNome()).isEqualTo("Ler");
    }

    // ---------- RN13: zero ou vários atributos ----------

    @Test
    void devePermitirHabitoSemAtributos_RN13() {
        saveDevolveOProprioHabito();

        Habito habito = habitoService.adicionarHabito(usuario, "Meditar", Set.of());

        assertThat(habito.getAtributos()).isEmpty();
    }

    @Test
    void deveVincularOsAtributosInformados_RN13() {
        saveDevolveOProprioHabito();
        when(atributoRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(saude));

        Habito habito = habitoService.adicionarHabito(usuario, "Correr", Set.of(1L));

        assertThat(habito.getAtributos()).containsExactly(saude);
    }

    @Test
    void deveTrocarOsAtributosAoEditar_RN13() {
        Habito habito = new Habito(usuario, "Correr");
        habito.trocarAtributos(Set.of(saude));
        when(habitoRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(habito));

        Habito editado = habitoService.editarHabito(1L, usuario, "Correr", Set.of());

        assertThat(editado.getAtributos()).isEmpty();
    }

    // ---------- RN14: nasce ativo ----------

    @Test
    void deveNascerAtivo_RN14() {
        saveDevolveOProprioHabito();

        Habito habito = habitoService.adicionarHabito(usuario, "Ler", Set.of());

        assertThat(habito.isAtivo()).isTrue();
    }

    // ---------- RN15: ativar e desativar ----------

    @Test
    void deveDesativarEAtivarOHabito_RN15() {
        Habito habito = new Habito(usuario, "Ler");
        when(habitoRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(habito));

        assertThat(habitoService.alterarAtivo(1L, usuario, false).isAtivo()).isFalse();
        assertThat(habitoService.alterarAtivo(1L, usuario, true).isAtivo()).isTrue();
    }

    @Test
    void deveListarSoOsAtivosQuandoOFiltroVier_RN15() {
        Habito ativo = new Habito(usuario, "Ler");
        when(habitoRepository.findByUsuarioAndAtivoOrderByIdAsc(usuario, true)).thenReturn(List.of(ativo));

        assertThat(habitoService.listarHabitos(usuario, true)).containsExactly(ativo);
        verify(habitoRepository, never()).findByUsuarioOrderByIdAsc(any());
    }

    @Test
    void deveListarTodosSemOFiltro_RN15() {
        habitoService.listarHabitos(usuario, null);

        verify(habitoRepository).findByUsuarioOrderByIdAsc(usuario);
        verify(habitoRepository, never()).findByUsuarioAndAtivoOrderByIdAsc(any(), any(Boolean.class));
    }

    // ---------- RN01: só os dados do próprio usuário ----------

    @Test
    void deveRecusarAtributoDeOutroUsuario_RN01() {
        when(atributoRepository.findByIdAndUsuario(99L, usuario)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> habitoService.adicionarHabito(usuario, "Correr", Set.of(99L)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verify(habitoRepository, never()).save(any());
    }

    @Test
    void deveResponderNaoEncontradoParaHabitoDeOutroUsuario_RN01() {
        when(habitoRepository.findByIdAndUsuario(7L, usuario)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> habitoService.editarHabito(7L, usuario, "Invadido", Set.of()))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> habitoService.alterarAtivo(7L, usuario, false))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> habitoService.excluirHabito(7L, usuario))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verify(habitoRepository, never()).delete(any());
    }

    // ---------- RN17: hábito a partir do hobby ----------

    @Test
    void deveCriarHabitoComUmaCopiaDosAtributosDoHobby_RN17() {
        saveDevolveOProprioHabito();
        Hobby violao = new Hobby(usuario, "Violão");
        violao.trocarAtributos(Set.of(saude));
        when(hobbyRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(violao));

        Habito habito = habitoService.criarAPartirDoHobby(1L, usuario, "  Praticar violão  ");

        assertThat(habito.getNome()).isEqualTo("Praticar violão");
        assertThat(habito.getAtributos()).containsExactly(saude);
        assertThat(habito.getHobbyOrigem()).isSameAs(violao);
        assertThat(habito.isAtivo()).isTrue();

        // É uma cópia: mexer nos atributos do hábito não muda os do hobby.
        habito.trocarAtributos(Set.of());
        assertThat(violao.getAtributos()).containsExactly(saude);
    }

    @Test
    void naoDeveCriarHabitoAPartirDeHobbyDesativado_RN15() {
        Hobby violao = new Hobby(usuario, "Violão");
        violao.setAtivo(false);
        when(hobbyRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(violao));

        assertThatThrownBy(() -> habitoService.criarAPartirDoHobby(1L, usuario, "Praticar violão"))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("regra").isEqualTo("RN15");
        verify(habitoRepository, never()).save(any());
    }

    @Test
    void deveRecusarNomeDuplicadoAoCriarAPartirDoHobby_RN13() {
        when(hobbyRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(new Hobby(usuario, "Violão")));
        when(habitoRepository.existsByUsuarioAndNomeIgnoreCase(usuario, "Praticar violão")).thenReturn(true);

        assertThatThrownBy(() -> habitoService.criarAPartirDoHobby(1L, usuario, "Praticar violão"))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("regra").isEqualTo("RN13");
        verify(habitoRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarHabitoAPartirDeHobbyDeOutroUsuario_RN01() {
        when(hobbyRepository.findByIdAndUsuario(9L, usuario)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> habitoService.criarAPartirDoHobby(9L, usuario, "Praticar violão"))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verify(habitoRepository, never()).save(any());
    }
}
