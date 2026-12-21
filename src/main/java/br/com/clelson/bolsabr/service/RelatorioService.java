package br.com.clelson.bolsabr.service;

import br.com.clelson.bolsabr.dto.ApuracaoVendaResponse;
import br.com.clelson.bolsabr.dto.OperacaoResponse;
import br.com.clelson.bolsabr.dto.PosicaoAtivoResponse;
import br.com.clelson.bolsabr.model.Operacao;
import br.com.clelson.bolsabr.model.TipoOperacao;
import br.com.clelson.bolsabr.repository.OperacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class RelatorioService {

    private final OperacaoRepository operacaoRepository;

    public RelatorioService(OperacaoRepository operacaoRepository) {
        this.operacaoRepository = operacaoRepository;
    }

    @Transactional(readOnly = true)
    public List<OperacaoResponse> consultarExtratoPorTickerEPeriodo(String ticker, LocalDate inicio, LocalDate fim) {
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }

        String tickerNormalizado = ticker.trim().toUpperCase();
        return operacaoRepository
                .findByTickerAndDataOperacaoBetweenOrderByDataOperacaoAscIdAsc(tickerNormalizado, inicio, fim)
                .stream()
                .map(OperacaoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PosicaoAtivoResponse> calcularPosicaoCustodia() {
        List<Operacao> historico = operacaoRepository.findAllByOrderByDataOperacaoAscIdAsc();
        Map<String, AcumuladorPosicao> mapaPosicoes = new TreeMap<>(); // TreeMap já ordena por Ticker (A-Z)

        for (Operacao op : historico) {
            AcumuladorPosicao acc = mapaPosicoes.computeIfAbsent(op.getTicker(), k -> new AcumuladorPosicao());

            if (op.getTipoOperacao() == TipoOperacao.COMPRA) {
                BigDecimal custoOperacao = op.getPrecoUnitario()
                        .multiply(BigDecimal.valueOf(op.getQuantidade()))
                        .add(op.getValorTaxas());

                acc.quantidade += op.getQuantidade();
                acc.custoTotal = acc.custoTotal.add(custoOperacao);
            }
            else if (op.getTipoOperacao() == TipoOperacao.VENDA) {
                if (acc.quantidade <= 0) {
                    continue;
                }
                BigDecimal precoMedioAtual = acc.custoTotal.divide(
                        BigDecimal.valueOf(acc.quantidade), 6, RoundingMode.HALF_EVEN
                );
                BigDecimal custoBaixado = precoMedioAtual.multiply(BigDecimal.valueOf(op.getQuantidade()));

                acc.quantidade -= op.getQuantidade();
                acc.custoTotal = acc.quantidade == 0
                        ? BigDecimal.ZERO
                        : acc.custoTotal.subtract(custoBaixado);
            }
        }

        // Retorna apenas os papéis com saldo positivo em custódia
        return mapaPosicoes.entrySet().stream()
                .filter(entry -> entry.getValue().quantidade > 0)
                .map(entry -> {
                    String ticker = entry.getKey();
                    AcumuladorPosicao acc = entry.getValue();
                    BigDecimal precoMedio = acc.custoTotal.divide(
                            BigDecimal.valueOf(acc.quantidade), 4, RoundingMode.HALF_EVEN
                    );
                    return new PosicaoAtivoResponse(
                            ticker,
                            acc.quantidade,
                            precoMedio,
                            acc.custoTotal.setScale(2, RoundingMode.HALF_EVEN)
                    );
                })
                .sorted(Comparator.comparing(PosicaoAtivoResponse::ticker))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApuracaoVendaResponse> apurarResultadoVendas() {
        List<Operacao> historico = operacaoRepository.findAllByOrderByDataOperacaoAscIdAsc();
        Map<String, AcumuladorPosicao> mapaPosicoes = new HashMap<>();
        List<ApuracaoVendaResponse> resultados = new ArrayList<>();

        for (Operacao op : historico) {
            AcumuladorPosicao acc = mapaPosicoes.computeIfAbsent(op.getTicker(), k -> new AcumuladorPosicao());

            if (op.getTipoOperacao() == TipoOperacao.COMPRA) {
                BigDecimal custoOperacao = op.getPrecoUnitario()
                        .multiply(BigDecimal.valueOf(op.getQuantidade()))
                        .add(op.getValorTaxas());

                acc.quantidade += op.getQuantidade();
                acc.custoTotal = acc.custoTotal.add(custoOperacao);
            } else if (op.getTipoOperacao() == TipoOperacao.VENDA) {
                BigDecimal precoMedioNaVenda = acc.quantidade > 0
                        ? acc.custoTotal.divide(BigDecimal.valueOf(acc.quantidade), 6, RoundingMode.HALF_EVEN)
                        : BigDecimal.ZERO;

                BigDecimal valorLiquidoVenda = op.getPrecoUnitario()
                        .multiply(BigDecimal.valueOf(op.getQuantidade()))
                        .subtract(op.getValorTaxas());

                BigDecimal custoProporcional = precoMedioNaVenda.multiply(BigDecimal.valueOf(op.getQuantidade()));
                BigDecimal lucroOuPrejuizo = valorLiquidoVenda.subtract(custoProporcional)
                        .setScale(2, RoundingMode.HALF_EVEN);

                resultados.add(new ApuracaoVendaResponse(
                        op.getId(),
                        op.getDataOperacao(),
                        op.getTicker(),
                        op.getQuantidade(),
                        op.getPrecoUnitario(),
                        op.getValorTaxas(),
                        precoMedioNaVenda.setScale(4, RoundingMode.HALF_EVEN),
                        lucroOuPrejuizo
                ));

                acc.quantidade -= op.getQuantidade();
                acc.custoTotal = acc.quantidade <= 0
                        ? BigDecimal.ZERO
                        : acc.custoTotal.subtract(custoProporcional);
            }
        }

        return resultados;
    }

    // Classe auxiliar interna para manter o estado acumulado durante o cálculo cronológico
    private static class AcumuladorPosicao {
        int quantidade = 0;
        BigDecimal custoTotal = BigDecimal.ZERO;
    }
}
