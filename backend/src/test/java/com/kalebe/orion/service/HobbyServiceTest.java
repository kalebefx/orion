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
import com.kalebe.orion.domain.Hobby;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.RecursoNaoEncontradoException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.AtributoRepository;
import com.kalebe.orion.repository.HobbyRepository;

/**
 * Testes de unidade do HobbyService: os repositories são mocks (falsos),
 * então o teste não usa banco e confere só as regras de negócio.
 */
@ExtendWith(MockitoExtension.class)
class HobbyServiceTest {

    @Mock
    private HobbyRepository hobbyRepository;

    @Mock
    private AtributoRepository atributoRepository;

    @InjectMocks
    private HobbyService hobbyService;

    private final Usuario usuario = new Usuario("Kalebe", "kalebe@orion.local", "hash");

    private final Atributo saude = new Atributo(usuario, "Saúde", "#2A9468", null);

    /** Faz o save() do mock devolver o próprio hobby que recebeu. */
    private void saveDevolveOProprioHobby() {
        when(hobbyRepository.save(any(Hobby.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    // ---------- RN13: nome ----------

    @Test
    void deveRemoverEspacosDoComecoEDoFimDoNome_RN13() {
        saveDevolveOProprioHobby();

        Hobby hobby = hobbyService.adicionarHobby(usuario, "  Tocar violão  ", Set.of());

        assertThat(hobby.getNome()).isEqualTo("Tocar violão");
    }

    @Test
    void deveRecusarNomeDuplicadoAoCriar_RN13() {
        when(hobbyRepository.existsByUsuarioAndNomeIgnoreCase(usuario, "tocar violão")).thenReturn(true);

        assertThatThrownBy(() -> hobbyService.adicionarHobby(usuario, "tocar violão", Set.of()))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("regra").isEqualTo("RN13");
        verify(hobbyRepository, never()).save(any());
    }

    @Test
    void deveRecusarNomeDeOutroHobbyAoEditar_RN13() {
        Hobby hobby = new Hobby(usuario, "Ler");
        when(hobbyRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(hobby));
        when(hobbyRepository.existsByUsuarioAndNomeIgnoreCaseAndIdNot(usuario, "Correr", 1L)).thenReturn(true);

        assertThatThrownBy(() -> hobbyService.editarHobby(1L, usuario, "Correr", Set.of()))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("regra").isEqualTo("RN13");
        assertThat(hobby.getNome()).isEqualTo("Ler");
    }

    @Test
    void devePermitirManterOProprioNomeAoEditar_RN13() {
        Hobby hobby = new Hobby(usuario, "Ler");
        when(hobbyRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(hobby));
        when(hobbyRepository.existsByUsuarioAndNomeIgnoreCaseAndIdNot(usuario, "Ler", 1L)).thenReturn(false);

        Hobby editado = hobbyService.editarHobby(1L, usuario, "Ler", Set.of());

        assertThat(editado.getNome()).isEqualTo("Ler");
    }

    // ---------- RN13: zero ou vários atributos ----------

    @Test
    void devePermitirHobbySemAtributos_RN13() {
        saveDevolveOProprioHobby();

        Hobby hobby = hobbyService.adicionarHobby(usuario, "Meditar", Set.of());

        assertThat(hobby.getAtributos()).isEmpty();
    }

    @Test
    void deveVincularOsAtributosInformados_RN13() {
        saveDevolveOProprioHobby();
        when(atributoRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(saude));

        Hobby hobby = hobbyService.adicionarHobby(usuario, "Correr", Set.of(1L));

        assertThat(hobby.getAtributos()).containsExactly(saude);
    }

    @Test
    void deveTrocarOsAtributosAoEditar_RN13() {
        Hobby hobby = new Hobby(usuario, "Correr");
        hobby.trocarAtributos(Set.of(saude));
        when(hobbyRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(hobby));

        Hobby editado = hobbyService.editarHobby(1L, usuario, "Correr", Set.of());

        assertThat(editado.getAtributos()).isEmpty();
    }

    // ---------- RN14: nasce ativo ----------

    @Test
    void deveNascerAtivo_RN14() {
        saveDevolveOProprioHobby();

        Hobby hobby = hobbyService.adicionarHobby(usuario, "Ler", Set.of());

        assertThat(hobby.isAtivo()).isTrue();
    }

    // ---------- RN15: ativar e desativar ----------

    @Test
    void deveDesativarEAtivarOHobby_RN15() {
        Hobby hobby = new Hobby(usuario, "Ler");
        when(hobbyRepository.findByIdAndUsuario(1L, usuario)).thenReturn(Optional.of(hobby));

        assertThat(hobbyService.alterarAtivo(1L, usuario, false).isAtivo()).isFalse();
        assertThat(hobbyService.alterarAtivo(1L, usuario, true).isAtivo()).isTrue();
    }

    @Test
    void deveListarSoOsAtivosQuandoOFiltroVier_RN15() {
        Hobby ativo = new Hobby(usuario, "Ler");
        when(hobbyRepository.findByUsuarioAndAtivoOrderByIdAsc(usuario, true)).thenReturn(List.of(ativo));

        assertThat(hobbyService.listarHobbies(usuario, true)).containsExactly(ativo);
        verify(hobbyRepository, never()).findByUsuarioOrderByIdAsc(any());
    }

    @Test
    void deveListarTodosSemOFiltro_RN15() {
        hobbyService.listarHobbies(usuario, null);

        verify(hobbyRepository).findByUsuarioOrderByIdAsc(usuario);
        verify(hobbyRepository, never()).findByUsuarioAndAtivoOrderByIdAsc(any(), any(Boolean.class));
    }

    // ---------- RN01: só os dados do próprio usuário ----------

    @Test
    void deveRecusarAtributoDeOutroUsuario_RN01() {
        when(atributoRepository.findByIdAndUsuario(99L, usuario)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> hobbyService.adicionarHobby(usuario, "Correr", Set.of(99L)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verify(hobbyRepository, never()).save(any());
    }

    @Test
    void deveResponderNaoEncontradoParaHobbyDeOutroUsuario_RN01() {
        when(hobbyRepository.findByIdAndUsuario(7L, usuario)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> hobbyService.editarHobby(7L, usuario, "Invadido", Set.of()))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> hobbyService.alterarAtivo(7L, usuario, false))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> hobbyService.excluirHobby(7L, usuario))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verify(hobbyRepository, never()).delete(any());
    }
}
