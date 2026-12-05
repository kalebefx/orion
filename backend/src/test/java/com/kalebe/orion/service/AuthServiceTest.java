package com.kalebe.orion.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.kalebe.orion.domain.Caderno;
import com.kalebe.orion.domain.Divisoria;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.CredenciaisInvalidasException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.repository.CadernoRepository;
import com.kalebe.orion.repository.DivisoriaRepository;
import com.kalebe.orion.repository.UsuarioRepository;

/**
 * Testes de unidade do cadastro: os repositories são mocks, e o BCrypt é o de verdade.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CadernoRepository cadernoRepository;

    @Mock
    private DivisoriaRepository divisoriaRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private AuthService authService;

    @BeforeEach
    void criarService() {
        authService = new AuthService(usuarioRepository, cadernoRepository, divisoriaRepository, passwordEncoder);
    }

    /** Faz os save() dos mocks devolverem o próprio objeto recebido. */
    private void saveDevolveOProprioObjeto() {
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(chamada -> chamada.getArgument(0));
        when(cadernoRepository.save(any(Caderno.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    @Test
    void deveGuardarSoOHashBCryptDaSenha_RN05() {
        when(usuarioRepository.findByEmailIgnoreCase("kalebe@orion.dev")).thenReturn(Optional.empty());
        saveDevolveOProprioObjeto();

        Usuario usuario = authService.cadastrar("Kalebe", "kalebe@orion.dev", "senha1234");

        assertThat(usuario.getSenhaHash()).isNotEqualTo("senha1234").startsWith("$2");
        assertThat(passwordEncoder.matches("senha1234", usuario.getSenhaHash())).isTrue();
    }

    @Test
    void deveCriarCadernoComADivisoriaGeral_RN08_RN29() {
        when(usuarioRepository.findByEmailIgnoreCase("kalebe@orion.dev")).thenReturn(Optional.empty());
        saveDevolveOProprioObjeto();

        Usuario usuario = authService.cadastrar("Kalebe", "kalebe@orion.dev", "senha1234");

        ArgumentCaptor<Caderno> caderno = ArgumentCaptor.forClass(Caderno.class);
        verify(cadernoRepository).save(caderno.capture());
        assertThat(caderno.getValue().getUsuario()).isSameAs(usuario);

        ArgumentCaptor<Divisoria> divisoria = ArgumentCaptor.forClass(Divisoria.class);
        verify(divisoriaRepository).save(divisoria.capture());
        assertThat(divisoria.getValue().getNome()).isEqualTo("Geral");
        assertThat(divisoria.getValue().getCaderno()).isSameAs(caderno.getValue());
    }

    @Test
    void deveGuardarOEmailEmMinusculasESemEspacos() {
        when(usuarioRepository.findByEmailIgnoreCase("kalebe@orion.dev")).thenReturn(Optional.empty());
        saveDevolveOProprioObjeto();

        Usuario usuario = authService.cadastrar("  Kalebe  ", "  Kalebe@Orion.DEV ", "senha1234");

        assertThat(usuario.getEmail()).isEqualTo("kalebe@orion.dev");
        assertThat(usuario.getNome()).isEqualTo("Kalebe");
    }

    @Test
    void deveRecusarEmailJaCadastrado_RN04() {
        when(usuarioRepository.findByEmailIgnoreCase("kalebe@orion.dev"))
                .thenReturn(Optional.of(new Usuario("Outro", "kalebe@orion.dev", "hash")));

        assertThatThrownBy(() -> authService.cadastrar("Kalebe", "Kalebe@orion.dev", "senha1234"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Já existe uma conta com este e-mail.")
                .extracting("regra").isEqualTo("RN04");

        verify(usuarioRepository, never()).save(any());
        verify(cadernoRepository, never()).save(any());
    }

    // ---------- Login (RF02, RN06) ----------

    private Usuario usuarioComSenha(String senha) {
        return new Usuario("Kalebe", "kalebe@orion.dev", passwordEncoder.encode(senha));
    }

    @Test
    void deveAutenticarComEmailESenhaCertos_RN06() {
        Usuario usuario = usuarioComSenha("senha1234");
        when(usuarioRepository.findByEmailIgnoreCase("kalebe@orion.dev")).thenReturn(Optional.of(usuario));

        assertThat(authService.autenticar(" Kalebe@Orion.dev ", "senha1234")).isSameAs(usuario);
    }

    @Test
    void deveRecusarSenhaErradaComMensagemGenerica_RN06() {
        when(usuarioRepository.findByEmailIgnoreCase("kalebe@orion.dev"))
                .thenReturn(Optional.of(usuarioComSenha("senha1234")));

        assertThatThrownBy(() -> authService.autenticar("kalebe@orion.dev", "senhaErrada9"))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("E-mail ou senha inválidos.");
    }

    @Test
    void deveRecusarEmailInexistenteComAMesmaMensagem_RN06() {
        when(usuarioRepository.findByEmailIgnoreCase("ninguem@orion.dev")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.autenticar("ninguem@orion.dev", "senha1234"))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("E-mail ou senha inválidos.");
    }
}
