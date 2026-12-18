package br.com.clelson.bolsabr.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NotaRequest(
        @NotNull(message = "A data do pregão é obrigatória")
        LocalDate dataPregao,

        @NotNull(message = "O valor total das taxas é obrigatório")
        @PositiveOrZero(message = "O valor total das taxas não pode ser negativo")
        BigDecimal valorTotalTaxas
) {}
