package com.kalebe.orion.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.kalebe.orion.domain.Aparencia;
import com.kalebe.orion.domain.DiaSemana;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.DadosInvalidosException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.UsuarioRepository;

/**
 * Testes de unidade do PerfilService: o repository é um mock (falso),
 * então o teste não usa banco e confere só as regras do perfil.
 */
@ExtendWith(MockitoExtension.class)
class PerfilServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PerfilService perfilService;

    private final Usuario usuario = usuarioComId(1L, "kalebe@orion.dev");

    /** Usuário com id: sem banco, o id só existe se for colocado na mão. */
    private static Usuario usuarioComId(Long id, String email) {
        Usuario u = new Usuario("Kalebe", email, "hash");
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }

    /** Faz o save() do mock devolver o próprio usuário que recebeu. */
    private void saveDevolveOProprioUsuario() {
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    // ---------- RN33: perfil padrão ----------

    @Test
    void deveNascerComOPerfilPadrao_RN33() {
        Usuario novo = new Usuario("Ana", "ana@orion.dev", "hash");

        assertThat(novo.getInicioSemana()).isEqualTo(DiaSemana.SEGUNDA);
        assertThat(novo.getAparencia()).isEqualTo(Aparencia.CLARO);
        assertThat(novo.getFusoHorario()).isEqualTo("America/Sao_Paulo");
        assertThat(novo.isLembretesAtivos()).isFalse();
    }

    // ---------- RF41: buscar ----------

    @Test
    void deveDevolverOProprioUsuarioAoBuscar() {
        assertThat(perfilService.buscar(usuario)).isSameAs(usuario);
    }

    // ---------- RF42, RF45–RF49: atualizar ----------

    @Test
    void deveAtualizarTodosOsCamposESalvar() {
        saveDevolveOProprioUsuario();

        Usuario atualizado = perfilService.atualizar(usuario, "Kalebe Xavier", "novo@orion.dev",
                DiaSemana.DOMINGO, Aparencia.ESCURO, "America/Manaus", true);

        assertThat(atualizado.getNome()).isEqualTo("Kalebe Xavier");
        assertThat(atualizado.getEmail()).isEqualTo("novo@orion.dev");
        assertThat(atualizado.getInicioSemana()).isEqualTo(DiaSemana.DOMINGO);
        assertThat(atualizado.getAparencia()).isEqualTo(Aparencia.ESCURO);
        assertThat(atualizado.getFusoHorario()).isEqualTo("America/Manaus");
        assertThat(atualizado.isLembretesAtivos()).isTrue();
        // O usuário vem do UsuarioLogado, fora da transação: sem o save, nada seria gravado.
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveRemoverEspacosDoNomeENormalizarOEmail() {
        saveDevolveOProprioUsuario();

        Usuario atualizado = perfilService.atualizar(usuario, "  Kalebe  ", "  Novo@Orion.DEV ",
                DiaSemana.SEGUNDA, Aparencia.CLARO, "America/Sao_Paulo", false);

        assertThat(atualizado.getNome()).isEqualTo("Kalebe");
        assertThat(atualizado.getEmail()).isEqualTo("novo@orion.dev");
    }

    // ---------- RN34: e-mail único ----------

    @Test
    void devePermitirManterOProprioEmail_RN34() {
        when(usuarioRepository.findByEmailIgnoreCase("kalebe@orion.dev")).thenReturn(Optional.of(usuario));
        saveDevolveOProprioUsuario();

        Usuario atualizado = perfilService.atualizar(usuario, "Kalebe", "kalebe@orion.dev",
                DiaSemana.SEGUNDA, Aparencia.ESCURO, "America/Sao_Paulo", false);

        assertThat(atualizado.getAparencia()).isEqualTo(Aparencia.ESCURO);
    }

    @Test
    void deveRecusarEmailDeOutraConta_RN34() {
        Usuario outro = usuarioComId(2L, "ana@orion.dev");
        when(usuarioRepository.findByEmailIgnoreCase("ana@orion.dev")).thenReturn(Optional.of(outro));

        assertThatThrownBy(() -> perfilService.atualizar(usuario, "Kalebe", "ana@orion.dev",
                DiaSemana.SEGUNDA, Aparencia.CLARO, "America/Sao_Paulo", false))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("regra").isEqualTo("RN34");
        verify(usuarioRepository, never()).save(any());
        // Validar antes de alterar: o objeto não fica "meio alterado".
        assertThat(usuario.getEmail()).isEqualTo("kalebe@orion.dev");
    }

    // ---------- Fuso IANA válido (docs/api.md, 17/12) ----------

    @Test
    void deveRecusarFusoInexistente() {
        assertThatThrownBy(() -> perfilService.atualizar(usuario, "Kalebe", "kalebe@orion.dev",
                DiaSemana.SEGUNDA, Aparencia.CLARO, "Marte/Base", false))
                .isInstanceOf(DadosInvalidosException.class);
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveRecusarFusoEmFormatoDeDeslocamento() {
        // "+03:00" é aceito pelo ZoneId.of, mas não é um fuso IANA.
        assertThatThrownBy(() -> perfilService.atualizar(usuario, "Kalebe", "kalebe@orion.dev",
                DiaSemana.SEGUNDA, Aparencia.CLARO, "+03:00", false))
                .isInstanceOf(DadosInvalidosException.class);
    }
}
