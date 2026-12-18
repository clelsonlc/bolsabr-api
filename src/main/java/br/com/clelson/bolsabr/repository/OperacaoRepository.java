package br.com.clelson.bolsabr.repository;

import br.com.clelson.bolsabr.model.Operacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface OperacaoRepository extends JpaRepository<Operacao, Long> {

    // Busca todas as operações de um pregão específico (usado no rateio da nota e no filtro por data)
    List<Operacao> findByDataOperacao(LocalDate dataOperacao);

    // Opcional, mas muito útil: lista operações ordenadas da mais recente para a mais antiga
    List<Operacao> findAllByOrderByDataOperacaoDescIdDesc();
}
