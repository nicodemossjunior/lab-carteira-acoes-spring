package one.digitalinnovation.carteira.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import one.digitalinnovation.carteira.dto.CarteiraConsolidada;
import one.digitalinnovation.carteira.service.CompraAcaoService;

/**
 * RestController que representa uma Facade para consultas consolidadas da carteira.
 */
@RestController
@RequestMapping("carteira")
public class CarteiraRestController {

	@Autowired
	private CompraAcaoService compraAcaoService;

	@GetMapping("/consolidado")
	public ResponseEntity<List<CarteiraConsolidada>> consolidarCarteira() {
		return ResponseEntity.ok(compraAcaoService.consolidarCarteira());
	}

	@GetMapping("/consolidado/{ticker}")
	public ResponseEntity<CarteiraConsolidada> consolidarPorTicker(@PathVariable String ticker) {
		return ResponseEntity.ok(compraAcaoService.consolidarPorTicker(ticker));
	}

}
