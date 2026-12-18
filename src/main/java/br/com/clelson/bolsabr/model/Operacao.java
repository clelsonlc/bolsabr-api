package br.com.clelson.bolsabr.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "operacoes")
public class Operacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @Column(name = "data_operacao", nullable = false)
    private LocalDate dataOperacao;

    @Size(max = 10)
    @NotNull
    @Column(name = "ticker", nullable = false, length = 10)
    private String ticker;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_operacao", nullable = false, length = 10)
    private TipoOperacao tipoOperacao;

    @NotNull
    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    @NotNull
    @Column(name = "preco_unitario", nullable = false, precision = 15, scale = 4)
    private BigDecimal precoUnitario;

    @NotNull
    @ColumnDefault("0.0000")
    @Column(name = "valor_taxas", nullable = false, precision = 15, scale = 4)
    private BigDecimal valorTaxas;

    public Operacao() {
    }

    public Operacao(
            @NotNull(message = "A data da operação é obrigatória")
            LocalDate dataPregao,
            String ticker,
            @NotNull(message = "O tipo de operação (COMPRA ou VENDA) é obrigatório")
            TipoOperacao tipoOperacao,
            @NotNull(message = "A quantidade é obrigatória")
            @Positive(message = "A quantidade deve ser maior que zero")
            Integer quantidade,
            @NotNull(message = "O preço unitário é obrigatório")
            @Positive(message = "O preço unitário deve ser maior que zero")
            BigDecimal procoUnitario,
            BigDecimal valorTaxas) {
        this.dataOperacao = dataPregao;
        this.ticker = ticker;
        this.tipoOperacao = tipoOperacao;
        this.quantidade = quantidade;
        this.precoUnitario = procoUnitario;
        this.valorTaxas = valorTaxas;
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
        this.ticker = ticker;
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
        this.valorTaxas = valorTaxas;
    }

}