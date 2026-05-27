package one.digitalinnovation.carteira.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import one.digitalinnovation.carteira.dto.AtivoMercadoResponse;
import one.digitalinnovation.carteira.dto.BrapiQuoteListResponse;
import one.digitalinnovation.carteira.dto.CarteiraConsolidada;
import one.digitalinnovation.carteira.model.CompraAcao;
import one.digitalinnovation.carteira.model.CompraAcaoRepository;
import one.digitalinnovation.carteira.service.BrapiService;
import one.digitalinnovation.carteira.service.CompraAcaoService;

/**
 * Implementacao da Strategy CompraAcaoService, tratada como Singleton pelo Spring.
 */
@Service
public class CompraAcaoServiceImpl implements CompraAcaoService {

	private static final int LIMITE_PADRAO = 10;
	private static final String SORT_BY_CHANGE = "change";
	private static final String SORT_ORDER_ASC = "asc";
	private static final String SORT_ORDER_DESC = "desc";
	private static final String TYPE_STOCK = "stock";

	@Autowired
	private CompraAcaoRepository compraAcaoRepository;
	@Autowired
	private BrapiService brapiService;

	@Override
	public Iterable<CompraAcao> buscarTodos() {
		return compraAcaoRepository.findAll();
	}

	@Override
	public CompraAcao buscarPorId(Long id) {
		Optional<CompraAcao> compra = compraAcaoRepository.findById(id);
		return compra.orElseThrow(() -> new NoSuchElementException("Compra de acao nao encontrada."));
	}

	@Override
	public Iterable<CompraAcao> buscarPorTicker(String ticker) {
		return compraAcaoRepository.findByTickerIgnoreCase(ticker);
	}

	@Override
	public void inserir(CompraAcao compra) {
		salvarCompra(compra);
	}

	@Override
	public void atualizar(Long id, CompraAcao compra) {
		Optional<CompraAcao> compraBd = compraAcaoRepository.findById(id);
		if (compraBd.isPresent()) {
			compra.setId(id);
			salvarCompra(compra);
		}
	}

	@Override
	public void deletar(Long id) {
		compraAcaoRepository.deleteById(id);
	}

	@Override
	public List<CarteiraConsolidada> consolidarCarteira() {
		Map<String, List<CompraAcao>> comprasPorTicker = new TreeMap<>();

		for (CompraAcao compra : compraAcaoRepository.findAll()) {
			String ticker = normalizarTicker(compra.getTicker());
			if (StringUtils.hasText(ticker)) {
				comprasPorTicker.computeIfAbsent(ticker, chave -> new ArrayList<>()).add(compra);
			}
		}

		List<CarteiraConsolidada> consolidado = new ArrayList<>();
		for (Map.Entry<String, List<CompraAcao>> entry : comprasPorTicker.entrySet()) {
			consolidado.add(consolidarCompras(entry.getKey(), entry.getValue()));
		}
		return consolidado;
	}

	@Override
	public CarteiraConsolidada consolidarPorTicker(String ticker) {
		String tickerNormalizado = normalizarTicker(ticker);
		Iterable<CompraAcao> compras = compraAcaoRepository.findByTickerIgnoreCase(tickerNormalizado);

		return consolidarCompras(tickerNormalizado, compras);
	}

	@Override
	public List<AtivoMercadoResponse> buscarMaioresAltas(Integer limite) {
		return buscarAtivosPorVariacao(SORT_ORDER_DESC, limite);
	}

	@Override
	public List<AtivoMercadoResponse> buscarMaioresBaixas(Integer limite) {
		return buscarAtivosPorVariacao(SORT_ORDER_ASC, limite);
	}

	private CarteiraConsolidada consolidarCompras(String ticker, Iterable<CompraAcao> compras) {
		Integer quantidadeTotal = 0;
		BigDecimal valorTotal = BigDecimal.ZERO;

		for (CompraAcao compra : compras) {
			Integer quantidade = compra.getQuantidade() == null ? 0 : compra.getQuantidade();
			BigDecimal preco = compra.getPreco() == null ? BigDecimal.ZERO : compra.getPreco();

			quantidadeTotal += quantidade;
			valorTotal = valorTotal.add(preco.multiply(BigDecimal.valueOf(quantidade)));
		}

		BigDecimal precoMedio = BigDecimal.ZERO;
		if (quantidadeTotal > 0) {
			precoMedio = valorTotal.divide(BigDecimal.valueOf(quantidadeTotal), 2, RoundingMode.HALF_UP);
		}

		return new CarteiraConsolidada(ticker, quantidadeTotal, valorTotal, precoMedio);
	}

	private void salvarCompra(CompraAcao compra) {
		compra.setTicker(normalizarTicker(compra.getTicker()));
		compraAcaoRepository.save(compra);
	}

	private String normalizarTicker(String ticker) {
		if (!StringUtils.hasText(ticker)) {
			return ticker;
		}
		return ticker.trim().toUpperCase();
	}

	private List<AtivoMercadoResponse> buscarAtivosPorVariacao(String sortOrder, Integer limite) {
		BrapiQuoteListResponse response = brapiService.listarAcoes(
				SORT_BY_CHANGE,
				sortOrder,
				normalizarLimite(limite),
				TYPE_STOCK);

		if (response == null || response.getStocks() == null) {
			return Collections.emptyList();
		}
		return new ArrayList<>(response.getStocks());
	}

	private Integer normalizarLimite(Integer limite) {
		if (limite == null || limite <= 0) {
			return LIMITE_PADRAO;
		}
		return limite;
	}

}
