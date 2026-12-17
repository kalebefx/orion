package com.kalebe.orion.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import com.kalebe.orion.config.SecurityConfig;
import com.kalebe.orion.config.UsuarioLogado;
import com.kalebe.orion.domain.Atributo;
import com.kalebe.orion.domain.Usuario;
import com.kalebe.orion.exception.RecursoNaoEncontradoException;
import com.kalebe.orion.exception.RegraNegocioException;
import com.kalebe.orion.service.AtributoService;

/**
 * Testa só a camada HTTP do AtributoController: rotas, status, JSON e o tratador de erros.
 * O service é um mock, então não usa banco. O jwt() simula uma requisição com token válido.
 */
@WebMvcTest(AtributoController.class)
@Import(SecurityConfig.class)
class AtributoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AtributoService atributoService;

    @MockitoBean
    private UsuarioLogado usuarioLogado;

    /** O SecurityConfig precisa de um JwtDecoder; nos testes, o jwt() abaixo já entrega um token pronto. */
    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final Usuario usuario = new Usuario("Dev", "dev@orion.local", "sem-login");

    @BeforeEach
    void usuarioDaRequisicao() {
        when(usuarioLogado.atual()).thenReturn(usuario);
    }

    /** Atributo como se tivesse vindo do banco (com id). */
    private Atributo atributoSalvo(Long id, String nome, String cor, String meta) {
        Atributo atributo = new Atributo(usuario, nome, cor, meta == null ? null : new BigDecimal(meta));
        ReflectionTestUtils.setField(atributo, "id", id);
        return atributo;
    }

    @Test
    void deveListarOsAtributos() throws Exception {
        when(atributoService.listarAtributos(usuario))
                .thenReturn(List.of(atributoSalvo(1L, "Saúde", "#2A9468", "7.5")));

        mockMvc.perform(get("/atributos").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Saúde"))
                .andExpect(jsonPath("$[0].metaHorasSemanais").value(7.5))
                .andExpect(jsonPath("$[0].usuario").doesNotExist());
    }

    @Test
    void deveCriarComStatus201EHeaderLocation() throws Exception {
        when(atributoService.adicionarAtributo(eq(usuario), eq("Saúde"), eq("#2A9468"), any()))
                .thenReturn(atributoSalvo(5L, "Saúde", "#2A9468", "7.5"));

        mockMvc.perform(post("/atributos").with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "Saúde", "cor": "#2A9468", "metaHorasSemanais": 7.5 }
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/atributos/5"))
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void deveResponder400ComAMensagemQuandoONomeForVazio_RN02() throws Exception {
        mockMvc.perform(post("/atributos").with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "   " }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O nome é obrigatório."));
    }

    @Test
    void deveResponder400QuandoAMetaNaoForEmPassosDe30Minutos_RN11() throws Exception {
        mockMvc.perform(post("/atributos").with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "Saúde", "metaHorasSemanais": 7.25 }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveResponder400QuandoOJsonForMalFormado() throws Exception {
        mockMvc.perform(post("/atributos").with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "Saúde",
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"));
    }

    @Test
    void deveResponder409ComARegraQuandoONomeForDuplicado_RN03() throws Exception {
        when(atributoService.adicionarAtributo(eq(usuario), eq("Saúde"), any(), any()))
                .thenThrow(new RegraNegocioException("RN03", "Já existe um atributo chamado 'Saúde'."));

        mockMvc.perform(post("/atributos").with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "Saúde" }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.regra").value("RN03"));
    }

    @Test
    void deveDevolverODetalheComAsContagensDeVinculos() throws Exception {
        when(atributoService.buscarAtributoPorId(1L, usuario))
                .thenReturn(atributoSalvo(1L, "Saúde", "#2A9468", null));

        mockMvc.perform(get("/atributos/1").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Saúde"))
                .andExpect(jsonPath("$.habitosVinculados").value(0))
                .andExpect(jsonPath("$.hobbiesVinculados").value(0))
                .andExpect(jsonPath("$.blocosVinculados").value(0));
    }

    @Test
    void deveResponder404ParaAtributoDeOutroUsuario_RN01() throws Exception {
        when(atributoService.buscarAtributoPorId(99L, usuario))
                .thenThrow(new RecursoNaoEncontradoException("Atributo não encontrado."));

        mockMvc.perform(get("/atributos/99").with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveEditar() throws Exception {
        when(atributoService.editarAtributo(eq(1L), eq(usuario), eq("Saúde e corpo"), any(), any()))
                .thenReturn(atributoSalvo(1L, "Saúde e corpo", "#2A9468", "10"));

        mockMvc.perform(put("/atributos/1").with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "Saúde e corpo", "metaHorasSemanais": 10 }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Saúde e corpo"));
    }

    @Test
    void deveExcluirComStatus204_RN12() throws Exception {
        mockMvc.perform(delete("/atributos/1").with(jwt()))
                .andExpect(status().isNoContent());

        verify(atributoService).excluirAtributo(1L, usuario);
    }

    @Test
    void deveResponder404AoExcluirAtributoDeOutroUsuario_RN01() throws Exception {
        doThrow(new RecursoNaoEncontradoException("Atributo não encontrado."))
                .when(atributoService).excluirAtributo(99L, usuario);

        mockMvc.perform(delete("/atributos/99").with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveResponder401SemToken() throws Exception {
        mockMvc.perform(get("/atributos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Não autorizado"));
    }
}
