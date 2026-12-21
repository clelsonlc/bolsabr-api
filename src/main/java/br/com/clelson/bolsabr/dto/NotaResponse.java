package br.com.clelson.bolsabr.dto;

import br.com.clelson.bolsabr.model.Nota;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NotaResponse(
        LocalDate dataPregao,
        BigDecimal valorTotalTaxas,
        Integer quantidadeOperacoesRateadas,
        BigDecimal volumeTotalPregao
) {
    public static NotaResponse fromEntity(Nota nota) {
        return new NotaResponse(
                nota.getDataPregao(),
                nota.getValorTotalTaxas(),
                null,
                null
        );
    }

    public static NotaResponse fromEntity(Nota nota, Integer quantidadeOperacoesRateadas, BigDecimal volumeTotalPregao) {
        return new NotaResponse(
                nota.getDataPregao(),
                nota.getValorTotalTaxas(),
                quantidadeOperacoesRateadas,
                volumeTotalPregao
        );
    }
}