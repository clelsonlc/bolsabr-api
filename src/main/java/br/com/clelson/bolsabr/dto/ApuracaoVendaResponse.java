package br.com.clelson.bolsabr.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ApuracaoVendaResponse(
        Long operacaoId,
        LocalDate dataVenda,
        String ticker,
        Integer quantidadeVendida,
        BigDecimal precoVendaUnitario,
        BigDecimal taxasVenda,
        BigDecimal precoMedioNaVenda,
        BigDecimal lucroOuPrejuizoLiquido
) {}
