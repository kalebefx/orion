package com.kalebe.orion;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

/**
 * Testes de integração de /hobbies no banco orion_test: regras que dependem
 * do banco de verdade (cascata, SET NULL, índice único) e não dão para provar com mock.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HobbyIntegracaoTest {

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

    /** Faz um POST com o token e devolve o id do que foi criado. */
    private Number criar(String token, String rota, String json) throws Exception {
        String resposta = mockMvc.perform(post(rota)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    @Test
    void deveCriarHobbyAtivoComOsAtributosESemHobbyOrigem_RN13_RN14() throws Exception {
        String token = cadastrarEEntrar();
        Number saude = criar(token, "/atributos", """
                {"nome": "Saúde"}""");

        mockMvc.perform(post("/hobbies")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "  Violão  ", "atributoIds": [%s]}""".formatted(saude)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", Matchers.containsString("/hobbies/")))
                .andExpect(jsonPath("$.nome").value("Violão"))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.atributos[0].nome").value("Saúde"))
                .andExpect(jsonPath("$.hobbyOrigem").doesNotExist());
    }

    @Test
    void deveResponder400SemOCampoAtributoIds() throws Exception {
        String token = cadastrarEEntrar();

        mockMvc.perform(post("/hobbies")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Violão"}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRecusarNomeDuplicadoIgnorandoMaiusculas_RN13() throws Exception {
        String token = cadastrarEEntrar();
        criar(token, "/hobbies", """
                {"nome": "Violão", "atributoIds": []}""");

        mockMvc.perform(post("/hobbies")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "  VIOLÃO  ", "atributoIds": []}"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.regra").value("RN13"));
    }

    @Test
    void devePermitirOMesmoNomeEmHabitoEHobby_RN13() throws Exception {
        // RN13: o nome é único "dentro do tipo". Hábito e hobby com o mesmo nome podem existir.
        String token = cadastrarEEntrar();
        criar(token, "/hobbies", """
                {"nome": "Leitura", "atributoIds": []}""");
        criar(token, "/habitos", """
                {"nome": "Leitura", "atributoIds": []}""");
    }

    @Test
    void deveDesativarEFiltrarPorAtivo_RN15() throws Exception {
        String token = cadastrarEEntrar();
        Number violao = criar(token, "/hobbies", """
                {"nome": "Violão", "atributoIds": []}""");
        criar(token, "/hobbies", """
                {"nome": "Xadrez", "atributoIds": []}""");

        mockMvc.perform(patch("/hobbies/" + violao + "/ativo")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"ativo": false}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        mockMvc.perform(get("/hobbies?ativo=true").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Xadrez"));

        mockMvc.perform(get("/hobbies").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void excluirAtributoDeveManterOHobbyEApenasRemoverOVinculo_RN12() throws Exception {
        String token = cadastrarEEntrar();
        Number saude = criar(token, "/atributos", """
                {"nome": "Saúde"}""");
        criar(token, "/hobbies", """
                {"nome": "Violão", "atributoIds": [%s]}""".formatted(saude));

        mockMvc.perform(delete("/atributos/" + saude).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // O hobby continua existindo, só sem o atributo (ON DELETE CASCADE em hobby_atributo).
        mockMvc.perform(get("/hobbies").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$[0].nome").value("Violão"))
                .andExpect(jsonPath("$[0].atributos").isEmpty());
    }

    @Test
    void detalheDoAtributoDeveContarHabitosEHobbiesVinculados_RN12() throws Exception {
        String token = cadastrarEEntrar();
        Number saude = criar(token, "/atributos", """
                {"nome": "Saúde"}""");
        criar(token, "/hobbies", """
                {"nome": "Violão", "atributoIds": [%s]}""".formatted(saude));
        criar(token, "/habitos", """
                {"nome": "Correr", "atributoIds": [%s]}""".formatted(saude));
        criar(token, "/habitos", """
                {"nome": "Nadar", "atributoIds": [%s]}""".formatted(saude));

        mockMvc.perform(get("/atributos/" + saude).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.habitosVinculados").value(2))
                .andExpect(jsonPath("$.hobbiesVinculados").value(1))
                .andExpect(jsonPath("$.blocosVinculados").value(0));
    }

    @Test
    void deveCriarVariosHabitosAPartirDoHobbyCopiandoOsAtributos_RN17() throws Exception {
        String token = cadastrarEEntrar();
        Number saude = criar(token, "/atributos", """
                {"nome": "Saúde"}""");
        Number violao = criar(token, "/hobbies", """
                {"nome": "Violão", "atributoIds": [%s]}""".formatted(saude));

        String resposta = mockMvc.perform(post("/hobbies/" + violao + "/habitos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Praticar violão"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", Matchers.containsString("/habitos/")))
                .andExpect(jsonPath("$.nome").value("Praticar violão"))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.atributos[0].nome").value("Saúde"))
                .andExpect(jsonPath("$.hobbyOrigem.id").value(violao))
                .andExpect(jsonPath("$.hobbyOrigem.nome").value("Violão"))
                .andReturn().getResponse().getContentAsString();
        Number habito = JsonPath.read(resposta, "$.id");

        // Um hobby origina vários hábitos.
        criar(token, "/hobbies/" + violao + "/habitos", """
                {"nome": "Aula de violão"}""");

        // Os atributos são uma cópia: editar o hábito não muda o hobby.
        mockMvc.perform(put("/habitos/" + habito)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Praticar violão", "atributoIds": []}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atributos").isEmpty())
                .andExpect(jsonPath("$.hobbyOrigem.nome").value("Violão"));

        mockMvc.perform(get("/hobbies").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$[0].atributos[0].nome").value("Saúde"));

        mockMvc.perform(get("/habitos").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].hobbyOrigem.nome").value("Violão"));
    }

    @Test
    void hobbyDesativadoNaoOriginaHabito_RN15() throws Exception {
        String token = cadastrarEEntrar();
        Number violao = criar(token, "/hobbies", """
                {"nome": "Violão", "atributoIds": []}""");
        mockMvc.perform(patch("/hobbies/" + violao + "/ativo")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"ativo": false}"""))
                .andExpect(status().isOk());

        mockMvc.perform(post("/hobbies/" + violao + "/habitos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Praticar violão"}"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.regra").value("RN15"));

        mockMvc.perform(get("/habitos").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void excluirHobbyDeveManterOsHabitosQueSoPerdemAOrigem_RN17() throws Exception {
        String token = cadastrarEEntrar();
        Number saude = criar(token, "/atributos", """
                {"nome": "Saúde"}""");
        Number violao = criar(token, "/hobbies", """
                {"nome": "Violão", "atributoIds": [%s]}""".formatted(saude));
        criar(token, "/hobbies/" + violao + "/habitos", """
                {"nome": "Praticar violão"}""");

        mockMvc.perform(delete("/hobbies/" + violao).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // O hábito continua, com os atributos, e só perde a origem (ON DELETE SET NULL).
        mockMvc.perform(get("/habitos").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$[0].nome").value("Praticar violão"))
                .andExpect(jsonPath("$[0].atributos[0].nome").value("Saúde"))
                .andExpect(jsonPath("$[0].hobbyOrigem").doesNotExist());

        mockMvc.perform(get("/hobbies").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$").isEmpty());
    }
}
