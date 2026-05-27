package one.digitalinnovation.carteira.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import one.digitalinnovation.carteira.model.CompraAcao;
import one.digitalinnovation.carteira.service.CompraAcaoService;

/**
 * RestController que representa uma Facade para a gestao de compras de acoes.
 */
@RestController
@RequestMapping("compras")
public class CompraAcaoRestController {

	@Autowired
	private CompraAcaoService compraAcaoService;

	@GetMapping
	public ResponseEntity<Iterable<CompraAcao>> buscarTodos() {
		return ResponseEntity.ok(compraAcaoService.buscarTodos());
	}

	@GetMapping("/{id}")
	public ResponseEntity<CompraAcao> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(compraAcaoService.buscarPorId(id));
	}

	@GetMapping("/ticker/{ticker}")
	public ResponseEntity<Iterable<CompraAcao>> buscarPorTicker(@PathVariable String ticker) {
		return ResponseEntity.ok(compraAcaoService.buscarPorTicker(ticker));
	}

	@PostMapping
	public ResponseEntity<CompraAcao> inserir(@RequestBody CompraAcao compra) {
		compraAcaoService.inserir(compra);
		return ResponseEntity.ok(compra);
	}

	@PutMapping("/{id}")
	public ResponseEntity<CompraAcao> atualizar(@PathVariable Long id, @RequestBody CompraAcao compra) {
		compraAcaoService.atualizar(id, compra);
		return ResponseEntity.ok(compra);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		compraAcaoService.deletar(id);
		return ResponseEntity.ok().build();
	}

}
