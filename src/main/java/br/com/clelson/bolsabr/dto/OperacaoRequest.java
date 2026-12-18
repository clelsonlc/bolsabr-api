package br.com.clelson.bolsabr.dto;

import br.com.clelson.bolsabr.model.TipoOperacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OperacaoRequest(
        @NotNull(message = "A data da operação é obrigatória")
        LocalDate dataOperacao,

        @NotBlank(message = "O ticker é obrigatório")
        @Size(max = 10, message = "O ticker deve ter no máximo 10 caracteres")
        String ticker,

        @NotNull(message = "O tipo de operação (COMPRA ou VENDA) é obrigatório")
        TipoOperacao tipoOperacao,

        @NotNull(message = "A quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade,

        @NotNull(message = "O preço unitário é obrigatório")
        @Positive(message = "O preço unitário deve ser maior que zero")
        BigDecimal precoUnitario
) {}
