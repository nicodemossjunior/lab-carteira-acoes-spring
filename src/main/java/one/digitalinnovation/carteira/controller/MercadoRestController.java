package one.digitalinnovation.carteira.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import one.digitalinnovation.carteira.dto.AtivoMercadoResponse;
import one.digitalinnovation.carteira.service.CompraAcaoService;

/**
 * RestController que representa uma Facade para consultas externas de mercado.
 */
@RestController
@RequestMapping("mercado")
public class MercadoRestController {

	@Autowired
	private CompraAcaoService compraAcaoService;

	@GetMapping("/maiores-altas")
	public ResponseEntity<List<AtivoMercadoResponse>> buscarMaioresAltas(
			@RequestParam(defaultValue = "10") Integer limite) {
		return ResponseEntity.ok(compraAcaoService.buscarMaioresAltas(limite));
	}

	@GetMapping("/maiores-baixas")
	public ResponseEntity<List<AtivoMercadoResponse>> buscarMaioresBaixas(
			@RequestParam(defaultValue = "10") Integer limite) {
		return ResponseEntity.ok(compraAcaoService.buscarMaioresBaixas(limite));
	}

}
