package br.com.clelson.bolsabr.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "notas")
public class Nota extends Auditable {
    @Id
    @Column(name = "data_pregao", nullable = false)
    private LocalDate id;

    @NotNull
    @Column(name = "valor_total_taxas", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorTotalTaxas;

    public Nota() {
    }

    public Nota(LocalDate data, BigDecimal totalTaxasNota) {
        this.id = data;
        this.valorTotalTaxas = totalTaxasNota;
    }

    public LocalDate getId() {
        return id;
    }

    public void setId(LocalDate id) {
        this.id = id;
    }

    public BigDecimal getValorTotalTaxas() {
        return valorTotalTaxas;
    }

    public void setValorTotalTaxas(BigDecimal valorTotalTaxas) {
        this.valorTotalTaxas = valorTotalTaxas;
    }

    public LocalDate getDataPregao() {
        return id;
    }
}