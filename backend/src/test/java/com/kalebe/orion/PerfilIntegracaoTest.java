package com.kalebe.orion;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

import com.jayway.jsonpath.JsonPath;

/**
 * Testes de integração de /perfil no banco orion_test: o perfil padrão criado no cadastro,
 * a gravação de verdade no banco e a troca de e-mail com login depois.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PerfilIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    private static String emailNovo() {
        return "teste-" + UUID.randomUUID() + "@orion.dev";
    }

    private void cadastrar(String email) throws Exception {
        mockMvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nome": "Teste", "email": "%s", "senha": "senha1234"}""".formatted(email)))
                .andExpect(status().isCreated());
    }

    private String entrar(String email) throws Exception {
        String resposta = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "%s", "senha": "senha1234"}""".formatted(email)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    /** Corpo completo do PUT /perfil (o PUT é completo: todos os campos são obrigatórios). */
    private static String perfil(String email, String inicioSemana, String aparencia, String fuso, boolean lembretes) {
        return """
                {"nome": "  Kalebe  ", "email": "%s", "inicioSemana": "%s", "aparencia": "%s",
                 "fusoHorario": "%s", "lembretesAtivos": %s}""".formatted(email, inicioSemana, aparencia, fuso, lembretes);
    }

    @Test
    void cadastroDeveCriarOPerfilPadrao_RN08_RN33() throws Exception {
        String email = emailNovo();
        cadastrar(email);
        String token = entrar(email);

        mockMvc.perform(get("/perfil").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Teste"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.inicioSemana").value("SEGUNDA"))
                .andExpect(jsonPath("$.aparencia").value("CLARO"))
                .andExpect(jsonPath("$.fusoHorario").value("America/Sao_Paulo"))
                .andExpect(jsonPath("$.lembretesAtivos").value(false))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void deveSalvarTodasAsPreferenciasNoBanco_RF42_RF45_RF49() throws Exception {
        String email = emailNovo();
        cadastrar(email);
        String token = entrar(email);

        mockMvc.perform(put("/perfil")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(perfil(email, "DOMINGO", "ESCURO", "America/Manaus", true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Kalebe"));

        // Um GET novo, que lê do banco: a mudança ficou gravada.
        mockMvc.perform(get("/perfil").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.nome").value("Kalebe"))
                .andExpect(jsonPath("$.inicioSemana").value("DOMINGO"))
                .andExpect(jsonPath("$.aparencia").value("ESCURO"))
                .andExpect(jsonPath("$.fusoHorario").value("America/Manaus"))
                .andExpect(jsonPath("$.lembretesAtivos").value(true));
    }

    @Test
    void deveRecusarEmailDeOutraConta_RN34() throws Exception {
        String emailAna = emailNovo();
        String emailBruno = emailNovo();
        cadastrar(emailAna);
        cadastrar(emailBruno);
        String tokenBruno = entrar(emailBruno);

        // Mesmo com maiúsculas, é o e-mail da Ana.
        mockMvc.perform(put("/perfil")
                        .header("Authorization", "Bearer " + tokenBruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(perfil(emailAna.toUpperCase(), "SEGUNDA", "CLARO", "America/Sao_Paulo", false)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.regra").value("RN34"));

        mockMvc.perform(get("/perfil").header("Authorization", "Bearer " + tokenBruno))
                .andExpect(jsonPath("$.email").value(emailBruno));
    }

    @Test
    void depoisDeTrocarOEmailDeveEntrarComONovoEOTokenAntigoContinuaValendo_RN34() throws Exception {
        String emailAntigo = emailNovo();
        String emailNovo = emailNovo();
        cadastrar(emailAntigo);
        String tokenAntigo = entrar(emailAntigo);

        mockMvc.perform(put("/perfil")
                        .header("Authorization", "Bearer " + tokenAntigo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(perfil(emailNovo, "SEGUNDA", "CLARO", "America/Sao_Paulo", false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(emailNovo));

        // O login passa a ser pelo e-mail novo...
        entrar(emailNovo);
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "senha": "senha1234"}""".formatted(emailAntigo)))
                .andExpect(status().isUnauthorized());

        // ...e o token antigo continua valendo, porque o sub do JWT é o id, não o e-mail.
        mockMvc.perform(get("/perfil").header("Authorization", "Bearer " + tokenAntigo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(emailNovo));
    }

    @Test
    void deveResponder400ParaDadosInvalidos() throws Exception {
        String email = emailNovo();
        cadastrar(email);
        String token = entrar(email);

        // Fuso que não existe.
        mockMvc.perform(put("/perfil").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(perfil(email, "SEGUNDA", "CLARO", "Marte/Base", false)))
                .andExpect(status().isBadRequest());

        // Valor fora do enum.
        mockMvc.perform(put("/perfil").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(perfil(email, "FERIADO", "CLARO", "America/Sao_Paulo", false)))
                .andExpect(status().isBadRequest());

        // Campo faltando: o PUT é completo.
        mockMvc.perform(put("/perfil").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Kalebe", "email": "%s"}""".formatted(email)))
                .andExpect(status().isBadRequest());

        // Nada mudou.
        mockMvc.perform(get("/perfil").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.nome").value("Teste"))
                .andExpect(jsonPath("$.fusoHorario").value("America/Sao_Paulo"));
    }

    @Test
    void semTokenDeveResponder401() throws Exception {
        mockMvc.perform(get("/perfil")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/perfil").contentType(MediaType.APPLICATION_JSON)
                        .content(perfil(emailNovo(), "SEGUNDA", "CLARO", "America/Sao_Paulo", false)))
                .andExpect(status().isUnauthorized());
    }
}
