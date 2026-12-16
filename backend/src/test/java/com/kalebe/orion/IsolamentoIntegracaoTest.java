package com.kalebe.orion;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
 * Teste de integração do isolamento por usuário (RN01, RNF03): com o token de um
 * usuário, tenta ler, editar e apagar o recurso de outro. Tem que responder 404.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IsolamentoIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    private static String emailNovo() {
        return "teste-" + UUID.randomUUID() + "@orion.dev";
    }

    /** Cadastra um usuário novo, faz o login e devolve o token dele. */
    private String cadastrarEEntrar() throws Exception {
        String email = emailNovo();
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
    void naoDeveLerEditarNemApagarAtributoDeOutroUsuario_RN01() throws Exception {
        String tokenAna = cadastrarEEntrar();
        String tokenBruno = cadastrarEEntrar();

        // A Ana cria um atributo, e guardamos o id dele.
        String resposta = mockMvc.perform(post("/atributos")
                        .header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Saúde"}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(resposta, "$.id");

        // O Bruno tenta ler, editar e apagar o atributo da Ana: 404 nos três.
        mockMvc.perform(get("/atributos/" + id).header("Authorization", "Bearer " + tokenBruno))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/atributos/" + id)
                        .header("Authorization", "Bearer " + tokenBruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Invadido"}"""))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/atributos/" + id).header("Authorization", "Bearer " + tokenBruno))
                .andExpect(status().isNotFound());

        // Na lista do Bruno, o atributo da Ana não aparece (ele ainda não criou nenhum).
        mockMvc.perform(get("/atributos").header("Authorization", "Bearer " + tokenBruno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        // A Ana continua com o atributo intacto: o PUT e o DELETE do Bruno não mudaram nada.
        mockMvc.perform(get("/atributos/" + id).header("Authorization", "Bearer " + tokenAna))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Saúde"));
    }

    @Test
    void naoDeveLerEditarDesativarNemApagarHabitoDeOutroUsuario_RN01() throws Exception {
        String tokenAna = cadastrarEEntrar();
        String tokenBruno = cadastrarEEntrar();

        // A Ana cria um hábito, e guardamos o id dele.
        String resposta = mockMvc.perform(post("/habitos")
                        .header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Ler", "atributoIds": []}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(resposta, "$.id");

        // O Bruno tenta editar, desativar e apagar o hábito da Ana: 404 nos três.
        mockMvc.perform(put("/habitos/" + id)
                        .header("Authorization", "Bearer " + tokenBruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Invadido", "atributoIds": []}"""))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/habitos/" + id + "/ativo")
                        .header("Authorization", "Bearer " + tokenBruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"ativo": false}"""))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/habitos/" + id).header("Authorization", "Bearer " + tokenBruno))
                .andExpect(status().isNotFound());

        // Na lista do Bruno, o hábito da Ana não aparece.
        mockMvc.perform(get("/habitos").header("Authorization", "Bearer " + tokenBruno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        // A Ana continua com o hábito intacto e ativo.
        mockMvc.perform(get("/habitos").header("Authorization", "Bearer " + tokenAna))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Ler"))
                .andExpect(jsonPath("$[0].ativo").value(true));
    }

    @Test
    void naoDeveVincularAtributoDeOutroUsuarioAoHabito_RN01() throws Exception {
        String tokenAna = cadastrarEEntrar();
        String tokenBruno = cadastrarEEntrar();

        String resposta = mockMvc.perform(post("/atributos")
                        .header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Saúde"}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number atributoDaAna = JsonPath.read(resposta, "$.id");

        // O Bruno tenta criar um hábito com o atributo da Ana: 404, e nada é criado.
        mockMvc.perform(post("/habitos")
                        .header("Authorization", "Bearer " + tokenBruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Correr", "atributoIds": [%s]}""".formatted(atributoDaAna)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/habitos").header("Authorization", "Bearer " + tokenBruno))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void naoDeveLerEditarDesativarNemApagarHobbyDeOutroUsuario_RN01() throws Exception {
        String tokenAna = cadastrarEEntrar();
        String tokenBruno = cadastrarEEntrar();

        String resposta = mockMvc.perform(post("/hobbies")
                        .header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Violão", "atributoIds": []}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(resposta, "$.id");

        // O Bruno tenta editar, desativar, apagar e criar um hábito a partir do hobby da Ana: 404.
        mockMvc.perform(put("/hobbies/" + id)
                        .header("Authorization", "Bearer " + tokenBruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Invadido", "atributoIds": []}"""))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/hobbies/" + id + "/ativo")
                        .header("Authorization", "Bearer " + tokenBruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"ativo": false}"""))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/hobbies/" + id + "/habitos")
                        .header("Authorization", "Bearer " + tokenBruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Praticar violão"}"""))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/hobbies/" + id).header("Authorization", "Bearer " + tokenBruno))
                .andExpect(status().isNotFound());

        // Na lista do Bruno, nada da Ana: nem o hobby, nem um hábito criado a partir dele.
        mockMvc.perform(get("/hobbies").header("Authorization", "Bearer " + tokenBruno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/habitos").header("Authorization", "Bearer " + tokenBruno))
                .andExpect(jsonPath("$").isEmpty());

        // A Ana continua com o hobby intacto e ativo.
        mockMvc.perform(get("/hobbies").header("Authorization", "Bearer " + tokenAna))
                .andExpect(jsonPath("$[0].nome").value("Violão"))
                .andExpect(jsonPath("$[0].ativo").value(true));
    }

    @Test
    void naoDeveVincularAtributoDeOutroUsuarioAoHobby_RN01() throws Exception {
        String tokenAna = cadastrarEEntrar();
        String tokenBruno = cadastrarEEntrar();

        String resposta = mockMvc.perform(post("/atributos")
                        .header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Saúde"}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number atributoDaAna = JsonPath.read(resposta, "$.id");

        mockMvc.perform(post("/hobbies")
                        .header("Authorization", "Bearer " + tokenBruno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Violão", "atributoIds": [%s]}""".formatted(atributoDaAna)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/hobbies").header("Authorization", "Bearer " + tokenBruno))
                .andExpect(jsonPath("$").isEmpty());
    }
}
