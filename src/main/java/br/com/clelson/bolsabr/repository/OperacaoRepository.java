package br.com.clelson.bolsabr.repository;

import br.com.clelson.bolsabr.model.Operacao;
import br.com.clelson.bolsabr.model.TipoOperacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface OperacaoRepository extends JpaRepository<Operacao, Long> {
    List<Operacao> findByDataOperacao(LocalDate dataOperacao);

    List<Operacao> findAllByOrderByDataOperacaoDescIdDesc();

    List<Operacao> findByTickerAndDataOperacaoBetweenOrderByDataOperacaoAscIdAsc(
            String ticker, LocalDate dataInicio, LocalDate dataFim
    );

    List<Operacao> findAllByOrderByDataOperacaoAscIdAsc();

    List<Operacao> findByDataOperacaoAndTipoOperacaoIn(LocalDate dataOperacao, Collection<TipoOperacao> tipos);
}
