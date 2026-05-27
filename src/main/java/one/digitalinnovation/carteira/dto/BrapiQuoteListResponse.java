package one.digitalinnovation.carteira.dto;

import java.util.ArrayList;
import java.util.List;

public class BrapiQuoteListResponse {

	private List<AtivoMercadoResponse> stocks = new ArrayList<>();

	public List<AtivoMercadoResponse> getStocks() {
		return stocks;
	}

	public void setStocks(List<AtivoMercadoResponse> stocks) {
		this.stocks = stocks;
	}

}
