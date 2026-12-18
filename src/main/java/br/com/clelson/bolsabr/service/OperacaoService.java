package br.com.clelson.bolsabr.service;

import br.com.clelson.bolsabr.dto.OperacaoRequest;
import br.com.clelson.bolsabr.dto.OperacaoResponse;
import br.com.clelson.bolsabr.model.Operacao;
import br.com.clelson.bolsabr.repository.NotaRepository;
import br.com.clelson.bolsabr.repository.OperacaoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class OperacaoService {

    private static final Logger log = LoggerFactory.getLogger(OperacaoService.class);

    private final OperacaoRepository operacaoRepository;
    private final NotaRepository notaRepository;

    public OperacaoService(OperacaoRepository operacaoRepository, NotaRepository notaRepository) {
        this.operacaoRepository = operacaoRepository;
        this.notaRepository = notaRepository;
    }

    @Transactional
    public OperacaoResponse incluir(OperacaoRequest request) {
        validarDiaAberto(request.dataOperacao());

        Operacao operacao = new Operacao(
                request.dataOperacao(),
                request.ticker().trim().toUpperCase(),
                request.tipoOperacao(),
                request.quantidade(),
                request.precoUnitario(),
                BigDecimal.ZERO
        );

        Operacao salva = operacaoRepository.save(operacao);
        log.info("Operação incluída: id={}, data={}, ticker={}, tipo={}",
                salva.getId(), salva.getDataOperacao(), salva.getTicker(), salva.getTipoOperacao());

        return OperacaoResponse.fromEntity(salva);
    }

    @Transactional(readOnly = true)
    public List<OperacaoResponse> listar(LocalDate data) {
        List<Operacao> operacoes = (data != null)
                ? operacaoRepository.findByDataOperacao(data)
                : operacaoRepository.findAllByOrderByDataOperacaoDescIdDesc();

        return operacoes.stream()
                .map(OperacaoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public OperacaoResponse buscarPorId(Long id) {
        Operacao operacao = buscarEntidadePorId(id);
        return OperacaoResponse.fromEntity(operacao);
    }

    @Transactional
    public OperacaoResponse atualizar(Long id, OperacaoRequest request) {
        Operacao existente = buscarEntidadePorId(id);

        // Verifica se tanto a data antiga quanto a nova estão abertas (sem nota fechada)
        validarDiaAberto(existente.getDataOperacao());
        if (!existente.getDataOperacao().equals(request.dataOperacao())) {
            validarDiaAberto(request.dataOperacao());
        }

        existente.setDataOperacao(request.dataOperacao());
        existente.setTicker(request.ticker().trim().toUpperCase());
        existente.setTipoOperacao(request.tipoOperacao());
        existente.setQuantidade(request.quantidade());
        existente.setPrecoUnitario(request.precoUnitario());

        Operacao atualizada = operacaoRepository.save(existente);
        log.info("Operação atualizada: id={}, data={}, ticker={}",
                atualizada.getId(), atualizada.getDataOperacao(), atualizada.getTicker());

        return OperacaoResponse.fromEntity(atualizada);
    }

    @Transactional
    public void excluir(Long id) {
        Operacao existente = buscarEntidadePorId(id);
        validarDiaAberto(existente.getDataOperacao());

        operacaoRepository.delete(existente);
        log.info("Operação excluída: id={}, data={}, ticker={}",
                id, existente.getDataOperacao(), existente.getTicker());
    }

    private Operacao buscarEntidadePorId(Long id) {
        return operacaoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Operação não encontrada com ID: " + id));
    }

    private void validarDiaAberto(LocalDate data) {
        if (notaRepository.existsById(data)) {
            throw new IllegalStateException(
                    "Não é possível alterar ou lançar operações na data " + data + " pois a nota do pregão já foi fechada. Exclua a nota antes."
            );
        }
    }
}
