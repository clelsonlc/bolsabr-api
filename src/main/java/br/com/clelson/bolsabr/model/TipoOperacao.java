package br.com.clelson.bolsabr.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

public enum TipoOperacao {
    COMPRA(1, true),

    VENDA(-1, true) {
        @Override
        public BigDecimal calcularNovoPrecoMedio(
                int qtdAtual,
                BigDecimal precoMedioAtual,
                int qtdOperacao,
                BigDecimal precoUnitarioOperacao,
                BigDecimal taxasOperacao
        ) {
            int novaQtd = calcularNovaQuantidade(qtdAtual, qtdOperacao);
            return (novaQtd <= 0) ? BigDecimal.ZERO : precoMedioAtual;
        }
    },

    BONIFICACAO(1, false);

    private final int sinal;
    private final boolean participaRateioNota;

    TipoOperacao(int sinal, boolean participaRateioNota) {
        this.sinal = sinal;
        this.participaRateioNota = participaRateioNota;
    }

    public int getSinal() {
        return sinal;
    }

    public boolean participaRateioNota() {
        return participaRateioNota;
    }

    public int calcularNovaQuantidade(int qtdAtual, int qtdOperacao) {
        return qtdAtual + (qtdOperacao * sinal);
    }

    // Implementação padrão para entradas (COMPRA e BONIFICACAO)
    public BigDecimal calcularNovoPrecoMedio(
            int qtdAtual,
            BigDecimal precoMedioAtual,
            int qtdOperacao,
            BigDecimal precoUnitarioOperacao,
            BigDecimal taxasOperacao
    ) {
        int novaQtd = calcularNovaQuantidade(qtdAtual, qtdOperacao);
        if (novaQtd <= 0)
            return BigDecimal.ZERO;

        BigDecimal taxasAplicaveis = (participaRateioNota && taxasOperacao != null)
                ? taxasOperacao
                : BigDecimal.ZERO;

        BigDecimal custoAnterior = precoMedioAtual.multiply(BigDecimal.valueOf(qtdAtual));
        BigDecimal custoEntrada = precoUnitarioOperacao
                .multiply(BigDecimal.valueOf(qtdOperacao))
                .add(taxasAplicaveis);

        return custoAnterior
                .add(custoEntrada)
                .divide(BigDecimal.valueOf(novaQtd), 4, RoundingMode.HALF_EVEN);
    }

    public static List<TipoOperacao> tiposRateaveis() {
        return Arrays.stream(values())
                .filter(TipoOperacao::participaRateioNota)
                .toList();
    }
}