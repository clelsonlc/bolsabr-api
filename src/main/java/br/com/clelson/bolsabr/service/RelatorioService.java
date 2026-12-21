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
        Map<String, AcumuladorPosicao> mapaPosicoes = new TreeMap<>(); // TreeMap já mantém ordenado por Ticker (A-Z)

        for (Operacao op : historico) {
            AcumuladorPosicao acc = mapaPosicoes.computeIfAbsent(op.getTicker(), k -> new AcumuladorPosicao());
            acc.processar(op);
        }

        return mapaPosicoes.entrySet().stream()
                .filter(entry -> entry.getValue().quantidade > 0)
                .map(entry -> {
                    String ticker = entry.getKey();
                    AcumuladorPosicao acc = entry.getValue();
                    BigDecimal custoTotal = acc.precoMedio
                            .multiply(BigDecimal.valueOf(acc.quantidade))
                            .setScale(2, RoundingMode.HALF_EVEN);

                    return new PosicaoAtivoResponse(
                            ticker,
                            acc.quantidade,
                            acc.precoMedio,
                            custoTotal
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApuracaoVendaResponse> apurarResultadoVendas() {
        List<Operacao> historico = operacaoRepository.findAllByOrderByDataOperacaoAscIdAsc();
        Map<String, AcumuladorPosicao> mapaPosicoes = new HashMap<>();
        List<ApuracaoVendaResponse> resultados = new ArrayList<>();

        for (Operacao op : historico) {
            AcumuladorPosicao acc = mapaPosicoes.computeIfAbsent(op.getTicker(), k -> new AcumuladorPosicao());

            if (op.getTipoOperacao() == TipoOperacao.VENDA) {
                BigDecimal precoMedioNaVenda = acc.precoMedio;

                BigDecimal valorLiquidoVenda = op.getPrecoUnitario()
                        .multiply(BigDecimal.valueOf(op.getQuantidade()))
                        .subtract(op.getValorTaxas());

                BigDecimal custoProporcional = precoMedioNaVenda
                        .multiply(BigDecimal.valueOf(op.getQuantidade()));

                BigDecimal lucroOuPrejuizo = valorLiquidoVenda
                        .subtract(custoProporcional)
                        .setScale(2, RoundingMode.HALF_EVEN);

                resultados.add(new ApuracaoVendaResponse(
                        op.getId(),
                        op.getDataOperacao(),
                        op.getTicker(),
                        op.getQuantidade(),
                        op.getPrecoUnitario(),
                        op.getValorTaxas(),
                        precoMedioNaVenda,
                        lucroOuPrejuizo
                ));
            }

            // Atualiza a posição usando as regras polimórficas do TipoOperacao (COMPRA, VENDA ou BONIFICACAO)
            acc.processar(op);
        }

        return resultados;
    }

    private static class AcumuladorPosicao {
        int quantidade = 0;
        BigDecimal precoMedio = BigDecimal.ZERO;

        void processar(Operacao op) {
            TipoOperacao tipo = op.getTipoOperacao();

            // Evita baixar saldo se houver uma venda órfã sem posição anterior
            if (tipo == TipoOperacao.VENDA && quantidade <= 0) {
                return;
            }

            precoMedio = tipo.calcularNovoPrecoMedio(
                    quantidade,
                    precoMedio,
                    op.getQuantidade(),
                    op.getPrecoUnitario(),
                    op.getValorTaxas()
            );

            quantidade = tipo.calcularNovaQuantidade(quantidade, op.getQuantidade());
        }
    }
}
