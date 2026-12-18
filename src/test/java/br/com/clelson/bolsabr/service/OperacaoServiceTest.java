package br.com.clelson.bolsabr.service;

import br.com.clelson.bolsabr.dto.OperacaoRequest;
import br.com.clelson.bolsabr.dto.OperacaoResponse;
import br.com.clelson.bolsabr.model.Operacao;
import br.com.clelson.bolsabr.model.TipoOperacao;
import br.com.clelson.bolsabr.repository.NotaRepository;
import br.com.clelson.bolsabr.repository.OperacaoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OperacaoServiceTest {

    @Mock
    private OperacaoRepository operacaoRepository;

    @Mock
    private NotaRepository notaRepository;

    @InjectMocks
    private OperacaoService operacaoService;

    @Test
    @DisplayName("Deve incluir operação normalizando ticker e calculando valor total")
    void deveIncluirOperacaoComSucesso() {
        LocalDate data = LocalDate.of(2026, 12, 18);
        OperacaoRequest request = new OperacaoRequest(data, " bbas3 ", TipoOperacao.COMPRA, 100, new BigDecimal("28.5000"));

        when(notaRepository.existsById(data)).thenReturn(false);
        when(operacaoRepository.save(any(Operacao.class))).thenAnswer(inv -> inv.getArgument(0));

        OperacaoResponse response = operacaoService.incluir(request);

        assertEquals("BBAS3", response.ticker());
        assertEquals(new BigDecimal("2850.00"), response.valorTotal());
        assertEquals(BigDecimal.ZERO, response.valorTaxas());
        verify(operacaoRepository, times(1)).save(any(Operacao.class));
    }

    @Test
    @DisplayName("Deve bloquear inclusão de operação quando a nota do dia já estiver fechada")
    void deveBloquearInclusaoEmDiaFechado() {
        LocalDate data = LocalDate.of(2026, 12, 18);
        OperacaoRequest request = new OperacaoRequest(data, "BBAS3", TipoOperacao.COMPRA, 100, new BigDecimal("28.5000"));

        when(notaRepository.existsById(data)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> operacaoService.incluir(request));
        verify(operacaoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve excluir operação quando o dia ainda estiver aberto")
    void deveExcluirOperacaoComSucesso() {
        LocalDate data = LocalDate.of(2026, 12, 18);
        Operacao operacao = new Operacao(data, "XPML11", TipoOperacao.COMPRA, 10, new BigDecimal("110.0000"), BigDecimal.ZERO);

        when(operacaoRepository.findById(1L)).thenReturn(Optional.of(operacao));
        when(notaRepository.existsById(data)).thenReturn(false);

        operacaoService.excluir(1L);

        verify(operacaoRepository, times(1)).delete(operacao);
    }

    @Test
    @DisplayName("Deve bloquear exclusão de operação quando a nota do dia já estiver fechada")
    void deveBloquearExclusaoEmDiaFechado() {
        LocalDate data = LocalDate.of(2026, 12, 18);
        Operacao operacao = new Operacao(data, "XPML11", TipoOperacao.COMPRA, 10, new BigDecimal("110.0000"), new BigDecimal("1.5000"));

        when(operacaoRepository.findById(1L)).thenReturn(Optional.of(operacao));
        when(notaRepository.existsById(data)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> operacaoService.excluir(1L));
        verify(operacaoRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Deve lançar EntityNotFoundException ao buscar ID inexistente")
    void deveLancarExcecaoParaIdInexistente() {
        when(operacaoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> operacaoService.buscarPorId(99L));
    }
}
