package br.com.clelson.bolsabr.service;

import br.com.clelson.bolsabr.dto.NotaRequest;
import br.com.clelson.bolsabr.dto.NotaResponse;
import br.com.clelson.bolsabr.model.Nota;
import br.com.clelson.bolsabr.model.Operacao;
import br.com.clelson.bolsabr.model.TipoOperacao;
import br.com.clelson.bolsabr.repository.NotaRepository;
import br.com.clelson.bolsabr.repository.OperacaoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class NotaService {

    private static final Logger log = LoggerFactory.getLogger(NotaService.class);
    private final NotaRepository notaRepository;
    private final OperacaoRepository operacaoRepository;

    public NotaService(NotaRepository notaRepository, OperacaoRepository operacaoRepository) {
        this.notaRepository = notaRepository;
        this.operacaoRepository = operacaoRepository;
    }

    @Transactional
    public NotaResponse lancarNotaERatear(NotaRequest request) {
        LocalDate data = request.dataPregao();
        if (notaRepository.existsById(data)) {
            throw new IllegalStateException("Já existe uma nota lançada para o pregão de " + data);
        }

        // Busca apenas operações de pregão (COMPRA e VENDA), ignorando eventos como BONIFICACAO
        List<Operacao> operacoes = operacaoRepository
                .findByDataOperacaoAndTipoOperacaoIn(data, TipoOperacao.tiposRateaveis());

        if (operacoes.isEmpty()) {
            throw new IllegalArgumentException("Não existem operações de pregão lançadas na data " + data + " para ratear taxas.");
        }

        // 1. Calcula o volume financeiro total sem arredondamento prévio para manter precisão no rateio
        BigDecimal volumeTotal = calcularVolumeTotal(operacoes);

        // 2. Identifica a operação de maior volume financeiro para absorver o resíduo de arredondamento
        Operacao operacaoMaiorValor = operacoes.stream()
                .max(Comparator.comparing(this::calcularVolume))
                .orElseThrow();

        BigDecimal totalTaxasNota = request.valorTotalTaxas();
        BigDecimal somaTaxasOutrasOperacoes = BigDecimal.ZERO;

        // 3. Calcula o rateio de todas as demais operações primeiro
        for (Operacao op : operacoes) {
            if (op == operacaoMaiorValor) {
                continue;
            }

            BigDecimal volumeOp = calcularVolume(op);
            BigDecimal taxaProporcional = totalTaxasNota
                    .multiply(volumeOp)
                    .divide(volumeTotal, 4, RoundingMode.HALF_EVEN);

            op.setValorTaxas(taxaProporcional);
            somaTaxasOutrasOperacoes = somaTaxasOutrasOperacoes.add(taxaProporcional);
        }

        // 4. Atribui o valor exato restante (com eventual diferença de centavos) à operação de maior valor
        BigDecimal taxaOperacaoMaiorValor = totalTaxasNota
                .subtract(somaTaxasOutrasOperacoes)
                .setScale(4, RoundingMode.HALF_EVEN);
        operacaoMaiorValor.setValorTaxas(taxaOperacaoMaiorValor);

        // 5. Salva a nota e atualiza todas as operações rateadas na mesma transação
        Nota notaSalva = notaRepository.save(new Nota(data, totalTaxasNota));
        operacaoRepository.saveAll(operacoes);

        log.info("Nota lançada e rateada: data={}, totalTaxas={}, qtdOperacoes={}, volumeTotal={}, idMaiorOperacao={}",
                data, totalTaxasNota, operacoes.size(), volumeTotal, operacaoMaiorValor.getId());

        return NotaResponse.fromEntity(
                notaSalva,
                operacoes.size(),
                volumeTotal.setScale(2, RoundingMode.HALF_EVEN)
        );
    }

    @Transactional(readOnly = true)
    public List<NotaResponse> listarTodas() {
        return notaRepository.findAll().stream()
                .map(NotaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public NotaResponse buscarPorDataPregao(LocalDate dataPregao) {
        Nota nota = notaRepository.findById(dataPregao)
                .orElseThrow(() -> new EntityNotFoundException("Nota não encontrada para o pregão de " + dataPregao));

        List<Operacao> operacoes = operacaoRepository
                .findByDataOperacaoAndTipoOperacaoIn(dataPregao, TipoOperacao.tiposRateaveis());
        BigDecimal volumeTotal = calcularVolumeTotal(operacoes).setScale(2, RoundingMode.HALF_EVEN);

        return NotaResponse.fromEntity(nota, operacoes.size(), volumeTotal);
    }

    @Transactional
    public void excluirNota(LocalDate dataPregao) {
        Nota nota = notaRepository.findById(dataPregao)
                .orElseThrow(() -> new EntityNotFoundException("Nota não encontrada para o pregão de " + dataPregao));

        // Zera novamente apenas as taxas das operações rateáveis daquele pregão
        List<Operacao> operacoes = operacaoRepository
                .findByDataOperacaoAndTipoOperacaoIn(dataPregao, TipoOperacao.tiposRateaveis());
        operacoes.forEach(op -> op.setValorTaxas(BigDecimal.ZERO));
        operacaoRepository.saveAll(operacoes);

        notaRepository.delete(nota);
        log.info("Nota excluída e taxas zeradas para o pregão de {}", dataPregao);
    }

    private BigDecimal calcularVolume(Operacao op) {
        return op.getPrecoUnitario().multiply(BigDecimal.valueOf(op.getQuantidade()));
    }

    private BigDecimal calcularVolumeTotal(List<Operacao> operacoes) {
        return operacoes.stream()
                .map(this::calcularVolume)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}