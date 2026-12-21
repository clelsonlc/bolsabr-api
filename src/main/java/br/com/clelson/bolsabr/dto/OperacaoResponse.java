package br.com.clelson.bolsabr.dto;

import br.com.clelson.bolsabr.model.Operacao;
import br.com.clelson.bolsabr.model.TipoOperacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OperacaoResponse(
        Long id,
        LocalDate dataOperacao,
        String ticker,
        TipoOperacao tipoOperacao,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal valorTaxas
) {
    public static OperacaoResponse fromEntity(Operacao op) {
        return new OperacaoResponse(
                op.getId(),
                op.getDataOperacao(),
                op.getTicker(),
                op.getTipoOperacao(),
                op.getQuantidade(),
                op.getPrecoUnitario(),
                op.getValorTaxas()
        );
    }
}