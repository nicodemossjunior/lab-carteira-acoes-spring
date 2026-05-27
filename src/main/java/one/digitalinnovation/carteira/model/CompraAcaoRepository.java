package one.digitalinnovation.carteira.model;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompraAcaoRepository extends CrudRepository<CompraAcao, Long> {

	Iterable<CompraAcao> findByTickerIgnoreCase(String ticker);

}
