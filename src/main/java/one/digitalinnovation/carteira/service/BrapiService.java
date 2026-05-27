package one.digitalinnovation.carteira.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import one.digitalinnovation.carteira.dto.BrapiQuoteListResponse;

/**
 * Client HTTP, criado via OpenFeign, para consumo da API brapi.dev.
 */
@FeignClient(name = "brapi", url = "${brapi.url:https://brapi.dev}")
public interface BrapiService {

	@GetMapping("/api/quote/list")
	BrapiQuoteListResponse listarAcoes(
			@RequestParam("sortBy") String sortBy,
			@RequestParam("sortOrder") String sortOrder,
			@RequestParam("limit") Integer limit,
			@RequestParam("type") String type);

}
