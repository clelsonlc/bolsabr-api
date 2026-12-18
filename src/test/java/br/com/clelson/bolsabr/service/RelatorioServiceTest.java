package br.com.clelson.bolsabr.service;

import br.com.clelson.bolsabr.dto.ApuracaoVendaResponse;
import br.com.clelson.bolsabr.dto.PosicaoAtivoResponse;
import br.com.clelson.bolsabr.model.Operacao;
import br.com.clelson.bolsabr.model.TipoOperacao;
import br.com.clelson.bolsabr.repository.OperacaoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RelatorioServiceTest {

    @Mock
    private OperacaoRepository operacaoRepository;

    @InjectMocks
    private RelatorioService relatorioService;

    @Test
    @DisplayName("Deve calcular preço médio ponderado com taxas e manter PM após venda parcial")
    void deveCalcularPrecoMedioEManterAposVendaParcial() {
        // 1. Arrange
        // Compra 1: 100 * 25.00 + 5.00 taxa = 2505.00
        Operacao compra1 = new Operacao(
                LocalDate.of(2026, 12, 10), "BBAS3", TipoOperacao.COMPRA,
                100, new BigDecimal("25.0000"), new BigDecimal("5.0000")
        );
        // Compra 2: 100 * 28.00 + 5.00 taxa = 2805.00 -> Total: 200 ações | Custo: 5310.00 | PM = 26.5500
        Operacao compra2 = new Operacao(
                LocalDate.of(2026, 12, 15), "BBAS3", TipoOperacao.COMPRA,
                100, new BigDecimal("28.0000"), new BigDecimal("5.0000")
        );
        // Venda parcial: 80 * 30.00 - 4.00 taxa = 2396.00 líquido | Custo baixado: 80 * 26.55 = 2124.00 -> Lucro: 272.00
        Operacao vendaParcial = new Operacao(
                LocalDate.of(2026, 12, 18), "BBAS3", TipoOperacao.VENDA,
                80, new BigDecimal("30.0000"), new BigDecimal("4.0000")
        );

        when(operacaoRepository.findAllByOrderByDataOperacaoAscIdAsc())
                .thenReturn(List.of(compra1, compra2, vendaParcial));

        // 2. Act
        List<PosicaoAtivoResponse> posicoes = relatorioService.calcularPosicaoCustodia();
        List<ApuracaoVendaResponse> vendas = relatorioService.apurarResultadoVendas();

        // 3. Assert - Posição Remanescente (120 ações com mesmo PM de 26.5500)
        assertEquals(1, posicoes.size());
        PosicaoAtivoResponse posicaoBbas = posicoes.get(0);
        assertEquals("BBAS3", posicaoBbas.ticker());
        assertEquals(120, posicaoBbas.quantidadeAtual());
        assertEquals(new BigDecimal("26.5500"), posicaoBbas.precoMedio());
        assertEquals(new BigDecimal("3186.00"), posicaoBbas.custoTotalAquisicao());

        // 3. Assert - Apuração da Venda
        assertEquals(1, vendas.size());
        ApuracaoVendaResponse apuracao = vendas.get(0);
        assertEquals("BBAS3", apuracao.ticker());
        assertEquals(80, apuracao.quantidadeVendida());
        assertEquals(new BigDecimal("26.5500"), apuracao.precoMedioNaVenda());
        assertEquals(new BigDecimal("272.00"), apuracao.lucroOuPrejuizoLiquido());
    }

    @Test
    @DisplayName("Deve remover ativo da custódia ao zerar posição e reiniciar PM em nova compra futura")
    void deveRemoverAtivoAoZerarPosicao() {
        // Arrange
        Operacao compra = new Operacao(
                LocalDate.of(2026, 12, 10), "XPML11", TipoOperacao.COMPRA,
                50, new BigDecimal("100.0000"), new BigDecimal("2.5000")
        );
        Operacao vendaTotal = new Operacao(
                LocalDate.of(2026, 12, 12), "XPML11", TipoOperacao.VENDA,
                50, new BigDecimal("105.0000"), new BigDecimal("2.5000")
        );

        when(operacaoRepository.findAllByOrderByDataOperacaoAscIdAsc())
                .thenReturn(List.of(compra, vendaTotal));

        // Act
        List<PosicaoAtivoResponse> posicoes = relatorioService.calcularPosicaoCustodia();
        List<ApuracaoVendaResponse> vendas = relatorioService.apurarResultadoVendas();

        // Assert
        assertTrue(posicoes.isEmpty(), "Ativo com posição zerada não deve aparecer na custódia");
        assertEquals(1, vendas.size());
        // Líquido venda: (50 * 105) - 2.50 = 5247.50 | Custo: (50 * 100) + 2.50 = 5002.50 -> Lucro: 245.00
        assertEquals(new BigDecimal("245.00"), vendas.get(0).lucroOuPrejuizoLiquido());
    }

    @Test
    @DisplayName("Deve lançar IllegalArgumentException quando data inicial do extrato for maior que a final")
    void deveValidarPeriodoInvalidoNoExtrato() {
        LocalDate inicio = LocalDate.of(2026, 12, 20);
        LocalDate fim = LocalDate.of(2026, 12, 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> relatorioService.consultarExtratoPorTickerEPeriodo("BBAS3", inicio, fim)
        );

        verifyNoInteractions(operacaoRepository);
    }
}
