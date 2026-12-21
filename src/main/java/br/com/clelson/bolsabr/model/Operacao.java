package br.com.clelson.bolsabr.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "operacoes")
@EntityListeners(AuditingEntityListener.class)
public class Operacao extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull(message = "A data da operação é obrigatória")
    @Column(name = "data_operacao", nullable = false)
    private LocalDate dataOperacao;

    @NotBlank(message = "O ticker é obrigatório")
    @Size(max = 10, message = "O ticker deve ter no máximo 10 caracteres")
    @Column(name = "ticker", nullable = false, length = 10)
    private String ticker;

    @NotNull(message = "O tipo de operação é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_operacao", nullable = false, length = 15)
    private TipoOperacao tipoOperacao;

    @NotNull(message = "A quantidade é obrigatória")
    @Positive(message = "A quantidade deve ser maior que zero")
    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    @NotNull(message = "O preço unitário é obrigatório")
    @Positive(message = "O preço unitário deve ser maior que zero")
    @Column(name = "preco_unitario", nullable = false, precision = 15, scale = 4)
    private BigDecimal precoUnitario;

    @NotNull
    @ColumnDefault("0.0000")
    @Column(name = "valor_taxas", nullable = false, precision = 15, scale = 4)
    private BigDecimal valorTaxas = BigDecimal.ZERO;

    public Operacao() {
    }

    public Operacao(
            LocalDate dataOperacao,
            String ticker,
            TipoOperacao tipoOperacao,
            Integer quantidade,
            BigDecimal precoUnitario,
            BigDecimal valorTaxas
    ) {
        this.dataOperacao = dataOperacao;
        this.ticker = (ticker != null) ? ticker.trim().toUpperCase() : null;
        this.tipoOperacao = tipoOperacao;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.valorTaxas = (valorTaxas != null) ? valorTaxas : BigDecimal.ZERO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDataOperacao() {
        return dataOperacao;
    }

    public void setDataOperacao(LocalDate dataOperacao) {
        this.dataOperacao = dataOperacao;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = (ticker != null) ? ticker.trim().toUpperCase() : null;
    }

    public TipoOperacao getTipoOperacao() {
        return tipoOperacao;
    }

    public void setTipoOperacao(TipoOperacao tipoOperacao) {
        this.tipoOperacao = tipoOperacao;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public BigDecimal getValorTaxas() {
        return valorTaxas;
    }

    public void setValorTaxas(BigDecimal valorTaxas) {
        this.valorTaxas = (valorTaxas != null) ? valorTaxas : BigDecimal.ZERO;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Operacao operacao)) return false;
        return id != null && id.equals(operacao.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
