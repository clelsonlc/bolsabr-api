package br.com.clelson.bolsabr.repository;

import br.com.clelson.bolsabr.model.Operacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface OperacaoRepository extends JpaRepository<Operacao, Long> {

    List<Operacao> findByDataOperacao(LocalDate dataOperacao);

    List<Operacao> findAllByOrderByDataOperacaoDescIdDesc();

    // 1. Extrato filtrado por ticker e período (ordenado do mais antigo para o mais recente)
    List<Operacao> findByTickerAndDataOperacaoBetweenOrderByDataOperacaoAscIdAsc(
            String ticker, LocalDate dataInicio, LocalDate dataFim
    );

    // 2. Histórico completo ordenado cronologicamente para cálculo de posição e preço médio
    List<Operacao> findAllByOrderByDataOperacaoAscIdAsc();
}
