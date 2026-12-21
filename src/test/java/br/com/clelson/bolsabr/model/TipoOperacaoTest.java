package br.com.clelson.bolsabr.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TipoOperacaoTest {

    @Test
    @DisplayName("COMPRA - Deve somar quantidade e calcular novo preço médio incluindo taxas")
    void deveCalcularQuantidadeEPrecoMedioNaCompra() {
        // Posição inicial: 100 ações a R$ 10,00 = R$ 1.000,00
        // Compra: 100 ações a R$ 12,00 + R$ 10,00 de taxas = R$ 1.210,00
        // Total: 200 ações / R$ 2.210,00 -> Novo PM = R$ 11,0500
        int novaQtd = TipoOperacao.COMPRA.calcularNovaQuantidade(100, 100);
        BigDecimal novoPm = TipoOperacao.COMPRA.calcularNovoPrecoMedio(
                100,
                new BigDecimal("10.0000"),
                100,
                new BigDecimal("12.0000"),
                new BigDecimal("10.0000")
        );

        assertEquals(200, novaQtd);
        assertEquals(new BigDecimal("11.0500"), novoPm);
    }

    @Test
    @DisplayName("COMPRA - Deve calcular preço médio inicial quando posição anterior for zero")
    void deveCalcularPrecoMedioInicialNaPrimeiraCompra() {
        int novaQtd = TipoOperacao.COMPRA.calcularNovaQuantidade(0, 100);
        BigDecimal novoPm = TipoOperacao.COMPRA.calcularNovoPrecoMedio(
                0,
                BigDecimal.ZERO,
                100,
                new BigDecimal("25.0000"),
                new BigDecimal("5.0000")
        );

        assertEquals(100, novaQtd);
        assertEquals(new BigDecimal("25.0500"), novoPm);
    }

    @Test
    @DisplayName("VENDA - Deve subtrair quantidade e manter preço médio inalterado na venda parcial")
    void deveManterPrecoMedioNaVendaParcial() {
        int novaQtd = TipoOperacao.VENDA.calcularNovaQuantidade(200, 50);
        BigDecimal novoPm = TipoOperacao.VENDA.calcularNovoPrecoMedio(
                200,
                new BigDecimal("15.5000"),
                50,
                new BigDecimal("20.0000"),
                new BigDecimal("5.0000")
        );

        assertEquals(150, novaQtd);
        assertEquals(new BigDecimal("15.5000"), novoPm);
    }

    @Test
    @DisplayName("VENDA - Deve zerar o preço médio quando liquidar toda a posição")
    void deveZerarPrecoMedioNaVendaTotal() {
        int novaQtd = TipoOperacao.VENDA.calcularNovaQuantidade(100, 100);
        BigDecimal novoPm = TipoOperacao.VENDA.calcularNovoPrecoMedio(
                100,
                new BigDecimal("15.5000"),
                100,
                new BigDecimal("20.0000"),
                new BigDecimal("5.0000")
        );

        assertEquals(0, novaQtd);
        assertEquals(BigDecimal.ZERO, novoPm);
    }

    @Test
    @DisplayName("BONIFICACAO - Deve somar quantidade e recalcular preço médio sem incluir taxas")
    void deveCalcularNovoPrecoMedioNaBonificacaoIgnorandoTaxas() {
        // Posição inicial: 100 ações a R$ 20,00 = R$ 2.000,00
        // Bonificação: 25 ações com custo atribuído de R$ 10,00 = R$ 250,00
        // Total: 125 ações / R$ 2.250,00 -> Novo PM = R$ 18,0000
        int novaQtd = TipoOperacao.BONIFICACAO.calcularNovaQuantidade(100, 25);
        BigDecimal novoPm = TipoOperacao.BONIFICACAO.calcularNovoPrecoMedio(
                100,
                new BigDecimal("20.0000"),
                25,
                new BigDecimal("10.0000"),
                new BigDecimal("99.9900") // Deve ser ignorado por não ser rateável
        );

        assertEquals(125, novaQtd);
        assertEquals(new BigDecimal("18.0000"), novoPm);
    }

    @Test
    @DisplayName("tiposRateaveis - Deve retornar apenas COMPRA e VENDA")
    void deveRetornarApenasTiposRateaveis() {
        List<TipoOperacao> rateaveis = TipoOperacao.tiposRateaveis();

        assertEquals(2, rateaveis.size());
        assertTrue(rateaveis.containsAll(List.of(TipoOperacao.COMPRA, TipoOperacao.VENDA)));
        assertFalse(rateaveis.contains(TipoOperacao.BONIFICACAO));
    }
}
