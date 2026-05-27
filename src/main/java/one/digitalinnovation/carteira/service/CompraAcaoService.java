package one.digitalinnovation.carteira.service;

import java.util.List;

import one.digitalinnovation.carteira.dto.AtivoMercadoResponse;
import one.digitalinnovation.carteira.dto.CarteiraConsolidada;
import one.digitalinnovation.carteira.model.CompraAcao;

/**
 * Interface que define o padrao Strategy no dominio de compras de acoes.
 */
public interface CompraAcaoService {

	Iterable<CompraAcao> buscarTodos();

	CompraAcao buscarPorId(Long id);

	Iterable<CompraAcao> buscarPorTicker(String ticker);

	void inserir(CompraAcao compra);

	void atualizar(Long id, CompraAcao compra);

	void deletar(Long id);

	List<CarteiraConsolidada> consolidarCarteira();

	CarteiraConsolidada consolidarPorTicker(String ticker);

	List<AtivoMercadoResponse> buscarMaioresAltas(Integer limite);

	List<AtivoMercadoResponse> buscarMaioresBaixas(Integer limite);

}
