package br.com.clelson.bolsabr.dto;

import br.com.clelson.bolsabr.model.Operacao;
import br.com.clelson.bolsabr.model.TipoOperacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record OperacaoResponse(
        Long id,
        LocalDate dataOperacao,
        String ticker,
        TipoOperacao tipoOperacao,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal valorTotal,
        BigDecimal valorTaxas
) {
    // Método auxiliar para converter a Entidade JPA em DTO de resposta
    public static OperacaoResponse fromEntity(Operacao operacao) {
        BigDecimal total = operacao.getPrecoUnitario()
                .multiply(BigDecimal.valueOf(operacao.getQuantidade()))
                .setScale(2, RoundingMode.HALF_EVEN);

        return new OperacaoResponse(
                operacao.getId(),
                operacao.getDataOperacao(),
                operacao.getTicker(),
                operacao.getTipoOperacao(),
                operacao.getQuantidade(),
                operacao.getPrecoUnitario(),
                total,
                operacao.getValorTaxas()
        );
    }
}
