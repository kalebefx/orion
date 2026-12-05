package com.kalebe.orion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.repository.CadernoRepository;
import com.kalebe.orion.repository.DivisoriaRepository;
import com.kalebe.orion.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;

/**
 * Teste de integração: sobe a API inteira com o banco orion_test e percorre o fluxo
 * real do card (cadastro → login → rota protegida com e sem token).
 * Cada teste usa um e-mail novo, para não depender de dados de outro teste.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AutenticacaoIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CadernoRepository cadernoRepository;

    @Autowired
    private DivisoriaRepository divisoriaRepository;

    private static String emailNovo() {
        return "teste-" + UUID.randomUUID() + "@orion.dev";
    }

    private void cadastrar(String email, String senha) throws Exception {
        mockMvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nome": "Kalebe", "email": "%s", "senha": "%s"}""".formatted(email, senha)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    private String login(String email, String senha) throws Exception {
        String resposta = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "%s", "senha": "%s"}""".formatted(email, senha)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.expiraEm").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    @Test
    void deveCadastrarFazerLoginEUsarORotaProtegidaComOToken() throws Exception {
        String email = emailNovo();
        cadastrar(email, "senha1234");
        String token = login(email, "senha1234");

        mockMvc.perform(get("/atributos").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void deveCriarOCadernoComADivisoriaGeralNoCadastro_RN08_RN29() throws Exception {
        String email = emailNovo();
        cadastrar(email, "senha1234");

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email).orElseThrow();
        var caderno = cadernoRepository.findByUsuario(usuario).orElseThrow();
        assertThat(divisoriaRepository.findByCadernoOrderByPosicaoAsc(caderno))
                .extracting("nome").containsExactly("Geral");
    }

    @Test
    void deveResponder401SemTokenOuComTokenInvalido() throws Exception {
        mockMvc.perform(get("/atributos"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/atributos").header("Authorization", "Bearer token-inventado"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveResponder401ComAMesmaMensagemParaSenhaErradaEEmailInexistente_RN06() throws Exception {
        String email = emailNovo();
        cadastrar(email, "senha1234");

        for (String corpo : new String[] {
                "{\"email\": \"%s\", \"senha\": \"senhaErrada9\"}".formatted(email),
                "{\"email\": \"%s\", \"senha\": \"senha1234\"}".formatted(emailNovo()) }) {
            mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(corpo))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("E-mail ou senha inválidos."));
        }
    }

    @Test
    void deveResponder409ParaEmailJaCadastrado_RN04() throws Exception {
        String email = emailNovo();
        cadastrar(email, "senha1234");

        mockMvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nome": "Outra", "email": "%s", "senha": "outra1234"}""".formatted(email.toUpperCase())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.regra").value("RN04"));
    }

    @Test
    void deveResponder400ParaSenhaFraca_RN05() throws Exception {
        mockMvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nome": "Kalebe", "email": "%s", "senha": "12345678"}""".formatted(emailNovo())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveDeixarAsRotasPublicasSemToken() throws Exception {
        mockMvc.perform(get("/health")).andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
