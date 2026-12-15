package com.kalebe.orion;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

import com.jayway.jsonpath.JsonPath;

/**
 * Testes de integração de /habitos no banco orion_test: regras que dependem
 * do banco de verdade (cascata, índice único) e não dão para provar com mock.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HabitoIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    /** Cadastra um usuário novo, faz o login e devolve o token dele. */
    private String cadastrarEEntrar() throws Exception {
        String email = "teste-" + UUID.randomUUID() + "@orion.dev";
        mockMvc.perform(post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nome": "Teste", "email": "%s", "senha": "senha1234"}""".formatted(email)))
                .andExpect(status().isCreated());

        String resposta = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "%s", "senha": "senha1234"}""".formatted(email)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    @Test
    void excluirAtributoDeveManterOHabitoEApenasRemoverOVinculo_RN12() throws Exception {
        String token = cadastrarEEntrar();

        String resposta = mockMvc.perform(post("/atributos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Saúde"}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number atributoId = JsonPath.read(resposta, "$.id");

        mockMvc.perform(post("/habitos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Correr", "atributoIds": [%s]}""".formatted(atributoId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.atributos[0].nome").value("Saúde"));

        // Excluir o atributo é sempre permitido (RN12)...
        mockMvc.perform(delete("/atributos/" + atributoId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // ...e o hábito continua existindo, só sem o atributo (ON DELETE CASCADE em habito_atributo).
        mockMvc.perform(get("/habitos").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Correr"))
                .andExpect(jsonPath("$[0].atributos").isEmpty());
    }

    @Test
    void deveRecusarNomeDuplicadoIgnorandoMaiusculas_RN13() throws Exception {
        String token = cadastrarEEntrar();

        mockMvc.perform(post("/habitos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Ler", "atributoIds": []}"""))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/habitos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "  LER  ", "atributoIds": []}"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.regra").value("RN13"));
    }
}
