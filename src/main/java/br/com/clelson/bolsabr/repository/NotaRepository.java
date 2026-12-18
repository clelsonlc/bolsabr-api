package br.com.clelson.bolsabr.repository;

import br.com.clelson.bolsabr.model.Nota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface NotaRepository extends JpaRepository<Nota, LocalDate> {
    // Não precisa declarar métodos extras agora:
    // existsById(LocalDate dataPregao) -> verifica se o dia já tem nota lançada
    // findById(LocalDate dataPregao)   -> busca a nota do dia
    // deleteById(LocalDate dataPregao) -> exclui a nota do dia
}
