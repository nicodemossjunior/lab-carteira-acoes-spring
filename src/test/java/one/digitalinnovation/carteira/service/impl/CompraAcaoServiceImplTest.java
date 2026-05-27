package one.digitalinnovation.carteira.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import one.digitalinnovation.carteira.dto.AtivoMercadoResponse;
import one.digitalinnovation.carteira.dto.BrapiQuoteListResponse;
import one.digitalinnovation.carteira.dto.CarteiraConsolidada;
import one.digitalinnovation.carteira.model.CompraAcao;
import one.digitalinnovation.carteira.model.CompraAcaoRepository;
import one.digitalinnovation.carteira.service.BrapiService;

@ExtendWith(MockitoExtension.class)
class CompraAcaoServiceImplTest {

	@Mock
	private CompraAcaoRepository compraAcaoRepository;
	@Mock
	private BrapiService brapiService;
	@InjectMocks
	private CompraAcaoServiceImpl compraAcaoService;

	@Test
	void deveCadastrarCompraComTickerNormalizado() {
		CompraAcao compra = criarCompra(" petr4 ", 100, "28.50");

		compraAcaoService.inserir(compra);

		assertEquals("PETR4", compra.getTicker());
		verify(compraAcaoRepository).save(compra);
	}

	@Test
	void deveBuscarComprasPorTickerIgnorandoCaixa() {
		when(compraAcaoRepository.findByTickerIgnoreCase("petr4")).thenReturn(Collections.emptyList());

		compraAcaoService.buscarPorTicker("petr4");

		verify(compraAcaoRepository).findByTickerIgnoreCase("petr4");
	}

	@Test
	void deveCalcularPrecoMedioDoEstoqueAtualPorTicker() {
		when(compraAcaoRepository.findByTickerIgnoreCase("PETR4")).thenReturn(Arrays.asList(
				criarCompra("PETR4", 100, "10.00"),
				criarCompra("PETR4", 50, "20.00")));

		CarteiraConsolidada consolidado = compraAcaoService.consolidarPorTicker("petr4");

		assertEquals("PETR4", consolidado.getTicker());
		assertEquals(150, consolidado.getQuantidadeTotal());
		assertEquals(new BigDecimal("2000.00"), consolidado.getValorTotal());
		assertEquals(new BigDecimal("13.33"), consolidado.getPrecoMedio());
	}

	@Test
	void deveConsolidarTodosOsAtivosDaCarteira() {
		when(compraAcaoRepository.findAll()).thenReturn(Arrays.asList(
				criarCompra("petr4", 100, "10.00"),
				criarCompra("VALE3", 10, "60.00"),
				criarCompra("PETR4", 50, "20.00")));

		List<CarteiraConsolidada> consolidado = compraAcaoService.consolidarCarteira();

		assertEquals(2, consolidado.size());
		assertEquals("PETR4", consolidado.get(0).getTicker());
		assertEquals(150, consolidado.get(0).getQuantidadeTotal());
		assertEquals(new BigDecimal("2000.00"), consolidado.get(0).getValorTotal());
		assertEquals(new BigDecimal("13.33"), consolidado.get(0).getPrecoMedio());
		assertEquals("VALE3", consolidado.get(1).getTicker());
		assertEquals(10, consolidado.get(1).getQuantidadeTotal());
		assertEquals(new BigDecimal("600.00"), consolidado.get(1).getValorTotal());
		assertEquals(new BigDecimal("60.00"), consolidado.get(1).getPrecoMedio());
	}

	@Test
	void deveAtualizarCompraExistente() {
		CompraAcao compra = criarCompra("vale3", 10, "60.00");
		when(compraAcaoRepository.findById(1L)).thenReturn(Optional.of(criarCompra("VALE3", 5, "55.00")));

		compraAcaoService.atualizar(1L, compra);

		assertEquals(1L, compra.getId());
		assertEquals("VALE3", compra.getTicker());
		verify(compraAcaoRepository).save(compra);
	}

	@Test
	void deveExcluirCompra() {
		compraAcaoService.deletar(1L);

		verify(compraAcaoRepository).deleteById(1L);
	}

	@Test
	void deveBuscarMaioresAltasComOrdenacaoDescendente() {
		BrapiQuoteListResponse response = new BrapiQuoteListResponse();
		response.setStocks(Collections.singletonList(new AtivoMercadoResponse()));
		when(brapiService.listarAcoes(any(), any(), any(), any())).thenReturn(response);

		List<AtivoMercadoResponse> ativos = compraAcaoService.buscarMaioresAltas(5);

		assertEquals(1, ativos.size());
		verify(brapiService).listarAcoes("change", "desc", 5, "stock");
	}

	@Test
	void deveBuscarMaioresBaixasComOrdenacaoAscendente() {
		BrapiQuoteListResponse response = new BrapiQuoteListResponse();
		response.setStocks(Collections.singletonList(new AtivoMercadoResponse()));
		when(brapiService.listarAcoes(any(), any(), any(), any())).thenReturn(response);

		List<AtivoMercadoResponse> ativos = compraAcaoService.buscarMaioresBaixas(5);

		assertEquals(1, ativos.size());
		verify(brapiService).listarAcoes("change", "asc", 5, "stock");
	}

	private CompraAcao criarCompra(String ticker, Integer quantidade, String preco) {
		CompraAcao compra = new CompraAcao();
		compra.setTicker(ticker);
		compra.setQuantidade(quantidade);
		compra.setPreco(new BigDecimal(preco));
		compra.setDataAquisicao(LocalDate.of(2026, 5, 26));
		return compra;
	}

}
