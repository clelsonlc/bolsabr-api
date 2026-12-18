package br.com.clelson.bolsabr.dto;

import java.math.BigDecimal;

public record PosicaoAtivoResponse(
        String ticker,
        Integer quantidadeAtual,
        BigDecimal precoMedio,
        BigDecimal custoTotalAquisicao
) {}
