package one.digitalinnovation.carteira.dto;

import java.math.BigDecimal;

public class CarteiraConsolidada {

	private String ticker;
	private Integer quantidadeTotal;
	private BigDecimal valorTotal;
	private BigDecimal precoMedio;

	public CarteiraConsolidada() {
	}

	public CarteiraConsolidada(String ticker, Integer quantidadeTotal, BigDecimal valorTotal, BigDecimal precoMedio) {
		this.ticker = ticker;
		this.quantidadeTotal = quantidadeTotal;
		this.valorTotal = valorTotal;
		this.precoMedio = precoMedio;
	}

	public String getTicker() {
		return ticker;
	}

	public void setTicker(String ticker) {
		this.ticker = ticker;
	}

	public Integer getQuantidadeTotal() {
		return quantidadeTotal;
	}

	public void setQuantidadeTotal(Integer quantidadeTotal) {
		this.quantidadeTotal = quantidadeTotal;
	}

	public BigDecimal getValorTotal() {
		return valorTotal;
	}

	public void setValorTotal(BigDecimal valorTotal) {
		this.valorTotal = valorTotal;
	}

	public BigDecimal getPrecoMedio() {
		return precoMedio;
	}

	public void setPrecoMedio(BigDecimal precoMedio) {
		this.precoMedio = precoMedio;
	}

}
