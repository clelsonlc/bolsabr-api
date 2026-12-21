package br.com.clelson.bolsabr.service;

import br.com.clelson.bolsabr.dto.NotaRequest;
import br.com.clelson.bolsabr.dto.NotaResponse;
import br.com.clelson.bolsabr.model.Nota;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotaServiceTest {

    @Mock
    private NotaRepository notaRepository;

    @Mock
    private OperacaoRepository operacaoRepository;

    @InjectMocks
    private NotaService notaService;

    @Test
    @DisplayName("Deve ratear taxas proporcionalmente e jogar resíduo de dízima na operação de maior valor")
    void deveRatearTaxasEJogarResiduoNaMaiorOperacao() {
        // 1. Arrange
        LocalDate data = LocalDate.of(2026, 12, 18);
        // Volumes: 1.000,00 (1/6) | 4.000,00 (4/6 - Maior) | 1.000,00 (1/6) -> Total: 6.000,00
        Operacao opMenor1 = new Operacao(data, "ITSA4", TipoOperacao.COMPRA, 100, new BigDecimal("10.0000"), BigDecimal.ZERO);
        Operacao opMaior = new Operacao(data, "BBAS3", TipoOperacao.COMPRA, 200, new BigDecimal("20.0000"), BigDecimal.ZERO);
        Operacao opMenor2 = new Operacao(data, "XPML11", TipoOperacao.VENDA, 10, new BigDecimal("100.0000"), BigDecimal.ZERO);

        List<Operacao> operacoes = List.of(opMenor1, opMaior, opMenor2);
        NotaRequest request = new NotaRequest(data, new BigDecimal("10.00"));

        when(notaRepository.existsById(data)).thenReturn(false);
        when(operacaoRepository.findByDataOperacaoAndTipoOperacaoIn(data, TipoOperacao.tiposRateaveis()))
                .thenReturn(operacoes);
        when(notaRepository.save(any(Nota.class))).thenAnswer(inv -> inv.getArgument(0));

        // 2. Act
        NotaResponse response = notaService.lancarNotaERatear(request);

        // 3. Assert
        // 10.00 * (1000 / 6000) = 1.6667 (arredondado) | Restante para opMaior = 10.00 - (1.6667 + 1.6667) = 6.6666
        assertEquals(new BigDecimal("1.6667"), opMenor1.getValorTaxas());
        assertEquals(new BigDecimal("1.6667"), opMenor2.getValorTaxas());
        assertEquals(new BigDecimal("6.6666"), opMaior.getValorTaxas());

        // Garante que a soma bate exatamente com o total da nota sem perder nem ganhar fração de centavo
        BigDecimal somaTaxas = opMenor1.getValorTaxas().add(opMenor2.getValorTaxas()).add(opMaior.getValorTaxas());
        assertEquals(0, new BigDecimal("10.00").compareTo(somaTaxas));

        assertEquals(3, response.quantidadeOperacoesRateadas());
        assertEquals(new BigDecimal("6000.00"), response.volumeTotalPregao());

        verify(notaRepository, times(1)).save(any(Nota.class));
        verify(operacaoRepository, times(1)).saveAll(operacoes);
    }

    @Test
    @DisplayName("Deve bloquear lançamento quando já existir nota para a data do pregão")
    void deveBloquearNotaDuplicada() {
        LocalDate data = LocalDate.of(2026, 12, 18);
        NotaRequest request = new NotaRequest(data, new BigDecimal("15.00"));

        when(notaRepository.existsById(data)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> notaService.lancarNotaERatear(request));
        verifyNoInteractions(operacaoRepository);
        verify(notaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve bloquear lançamento de nota quando não houver operações rateáveis no dia")
    void deveBloquearNotaSemOperacoes() {
        LocalDate data = LocalDate.of(2026, 12, 18);
        NotaRequest request = new NotaRequest(data, new BigDecimal("15.00"));

        when(notaRepository.existsById(data)).thenReturn(false);
        when(operacaoRepository.findByDataOperacaoAndTipoOperacaoIn(data, TipoOperacao.tiposRateaveis()))
                .thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () -> notaService.lancarNotaERatear(request));
        verify(notaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve listar todas as notas cadastradas")
    void deveListarTodasNotas() {
        Nota nota1 = new Nota(LocalDate.of(2026, 12, 18), new BigDecimal("10.00"));
        Nota nota2 = new Nota(LocalDate.of(2026, 12, 19), new BigDecimal("25.50"));

        when(notaRepository.findAll()).thenReturn(List.of(nota1, nota2));

        List<NotaResponse> resultado = notaService.listarTodas();

        assertEquals(2, resultado.size());
        assertEquals(LocalDate.of(2026, 12, 18), resultado.get(0).dataPregao());
        assertEquals(new BigDecimal("25.50"), resultado.get(1).valorTotalTaxas());
        assertNull(resultado.get(0).quantidadeOperacoesRateadas());
        assertNull(resultado.get(0).volumeTotalPregao());
    }

    @Test
    @DisplayName("Deve buscar nota por data do pregão e calcular quantidade de operações e volume total")
    void deveBuscarNotaPorDataPregaoComTotais() {
        LocalDate data = LocalDate.of(2026, 12, 18);
        Nota nota = new Nota(data, new BigDecimal("10.00"));
        Operacao op1 = new Operacao(data, "BBAS3", TipoOperacao.COMPRA, 100, new BigDecimal("25.0000"), new BigDecimal("6.0000"));
        Operacao op2 = new Operacao(data, "ITSA4", TipoOperacao.COMPRA, 100, new BigDecimal("10.0000"), new BigDecimal("4.0000"));

        when(notaRepository.findById(data)).thenReturn(Optional.of(nota));
        when(operacaoRepository.findByDataOperacaoAndTipoOperacaoIn(data, TipoOperacao.tiposRateaveis()))
                .thenReturn(List.of(op1, op2));

        NotaResponse response = notaService.buscarPorDataPregao(data);

        assertEquals(data, response.dataPregao());
        assertEquals(new BigDecimal("10.00"), response.valorTotalTaxas());
        assertEquals(2, response.quantidadeOperacoesRateadas());
        assertEquals(new BigDecimal("3500.00"), response.volumeTotalPregao());
    }

    @Test
    @DisplayName("Deve lançar EntityNotFoundException ao buscar nota inexistente por data")
    void deveLancarExcecaoAoBuscarNotaInexistente() {
        LocalDate data = LocalDate.of(2026, 12, 18);
        when(notaRepository.findById(data)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> notaService.buscarPorDataPregao(data));
        verifyNoInteractions(operacaoRepository);
    }

    @Test
    @DisplayName("Deve zerar as taxas das operações rateáveis ao excluir a nota do dia")
    void deveZerarTaxasAoExcluirNota() {
        LocalDate data = LocalDate.of(2026, 12, 18);
        Nota nota = new Nota(data, new BigDecimal("10.00"));
        Operacao op1 = new Operacao(data, "BBAS3", TipoOperacao.COMPRA, 100, new BigDecimal("25.0000"), new BigDecimal("6.0000"));
        Operacao op2 = new Operacao(data, "ITSA4", TipoOperacao.COMPRA, 100, new BigDecimal("10.0000"), new BigDecimal("4.0000"));

        when(notaRepository.findById(data)).thenReturn(Optional.of(nota));
        when(operacaoRepository.findByDataOperacaoAndTipoOperacaoIn(data, TipoOperacao.tiposRateaveis()))
                .thenReturn(List.of(op1, op2));

        notaService.excluirNota(data);

        assertEquals(BigDecimal.ZERO, op1.getValorTaxas());
        assertEquals(BigDecimal.ZERO, op2.getValorTaxas());
        verify(operacaoRepository, times(1)).saveAll(List.of(op1, op2));
        verify(notaRepository, times(1)).delete(nota);
    }

    @Test
    @DisplayName("Deve lançar EntityNotFoundException ao tentar excluir nota inexistente")
    void deveLancarExcecaoAoExcluirNotaInexistente() {
        LocalDate data = LocalDate.of(2026, 12, 18);
        when(notaRepository.findById(data)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> notaService.excluirNota(data));
        verifyNoInteractions(operacaoRepository);
    }
}
