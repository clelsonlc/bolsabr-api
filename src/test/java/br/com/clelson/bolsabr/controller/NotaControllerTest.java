package br.com.clelson.bolsabr.controller;

import br.com.clelson.bolsabr.dto.NotaRequest;
import br.com.clelson.bolsabr.dto.NotaResponse;
import br.com.clelson.bolsabr.repository.UsuarioRepository;
import br.com.clelson.bolsabr.security.TokenService;
import br.com.clelson.bolsabr.service.NotaService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotaController.class)
@AutoConfigureMockMvc(addFilters = false)
class NotaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private NotaService notaService;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    @DisplayName("POST /api/v1/notas - Deve retornar 201 Created, header Location e corpo da nota rateada")
    void deveLancarNotaComSucesso() throws Exception {
        LocalDate data = LocalDate.of(2026, 12, 18);
        NotaRequest request = new NotaRequest(data, new BigDecimal("10.00"));
        NotaResponse response = new NotaResponse(data, new BigDecimal("10.00"), 3, new BigDecimal("6000.00"));

        when(notaService.lancarNotaERatear(any(NotaRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/notas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(header().string("Location", endsWith("/api/v1/notas/2026-12-18")))
                .andExpect(jsonPath("$.dataPregao").value("2026-12-18"))
                .andExpect(jsonPath("$.valorTotalTaxas").value(10.00))
                .andExpect(jsonPath("$.quantidadeOperacoesRateadas").value(3))
                .andExpect(jsonPath("$.volumeTotalPregao").value(6000.00));
    }

    @Test
    @DisplayName("POST /api/v1/notas - Deve retornar 400 Bad Request quando dados de entrada forem inválidos")
    void deveRetornar400QuandoRequestInvalido() throws Exception {
        String jsonInvalido = "{}";

        mockMvc.perform(post("/api/v1/notas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de Validação"))
                .andExpect(jsonPath("$.detalhes").isArray());

        verifyNoInteractions(notaService);
    }

    @Test
    @DisplayName("POST /api/v1/notas - Deve retornar 409 Conflict quando já existir nota na data")
    void deveRetornar409QuandoNotaDuplicada() throws Exception {
        LocalDate data = LocalDate.of(2026, 12, 18);
        NotaRequest request = new NotaRequest(data, new BigDecimal("10.00"));

        when(notaService.lancarNotaERatear(any(NotaRequest.class)))
                .thenThrow(new IllegalStateException("Já existe uma nota lançada para o pregão de " + data));

        mockMvc.perform(post("/api/v1/notas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.erro").value("Conflito de Recurso"));
    }

    @Test
    @DisplayName("GET /api/v1/notas - Deve retornar 200 OK com lista de notas")
    void deveListarTodasNotas() throws Exception {
        NotaResponse nota1 = new NotaResponse(LocalDate.of(2026, 12, 18), new BigDecimal("10.00"), null, null);
        NotaResponse nota2 = new NotaResponse(LocalDate.of(2026, 12, 19), new BigDecimal("25.50"), null, null);

        when(notaService.listarTodas()).thenReturn(List.of(nota1, nota2));

        mockMvc.perform(get("/api/v1/notas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].dataPregao").value("2026-12-18"))
                .andExpect(jsonPath("$[1].valorTotalTaxas").value(25.50));
    }

    @Test
    @DisplayName("GET /api/v1/notas/{dataPregao} - Deve retornar 200 OK com detalhes da nota")
    void deveConsultarNotaPorData() throws Exception {
        LocalDate data = LocalDate.of(2026, 12, 18);
        NotaResponse response = new NotaResponse(data, new BigDecimal("10.00"), 2, new BigDecimal("3500.00"));

        when(notaService.buscarPorDataPregao(data)).thenReturn(response);

        mockMvc.perform(get("/api/v1/notas/{dataPregao}", "2026-12-18"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dataPregao").value("2026-12-18"))
                .andExpect(jsonPath("$.quantidadeOperacoesRateadas").value(2))
                .andExpect(jsonPath("$.volumeTotalPregao").value(3500.00));
    }

    @Test
    @DisplayName("GET /api/v1/notas/{dataPregao} - Deve retornar 404 Not Found quando nota não existir")
    void deveRetornar404QuandoNotaNaoEncontrada() throws Exception {
        LocalDate data = LocalDate.of(2026, 12, 18);

        when(notaService.buscarPorDataPregao(data))
                .thenThrow(new EntityNotFoundException("Nota não encontrada para o pregão de " + data));

        mockMvc.perform(get("/api/v1/notas/{dataPregao}", "2026-12-18"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Recurso Não Encontrado"));
    }

    @Test
    @DisplayName("GET /api/v1/notas/{dataPregao} - Deve retornar 400 Bad Request quando data na URL for malformada")
    void deveRetornar400QuandoDataUrlInvalida() throws Exception {
        mockMvc.perform(get("/api/v1/notas/{dataPregao}", "data-invalida"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Parâmetro de URL Inválido"));

        verifyNoInteractions(notaService);
    }

    @Test
    @DisplayName("DELETE /api/v1/notas/{dataPregao} - Deve retornar 204 No Content ao excluir nota")
    void deveExcluirNotaComSucesso() throws Exception {
        LocalDate data = LocalDate.of(2026, 12, 18);
        doNothing().when(notaService).excluirNota(data);

        mockMvc.perform(delete("/api/v1/notas/{dataPregao}", "2026-12-18"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(notaService, times(1)).excluirNota(data);
    }
}
