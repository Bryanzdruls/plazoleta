package brian.plazoleta.plazoleta.model.plato.gateways;

import brian.plazoleta.plazoleta.model.plato.Plato;
import reactor.core.publisher.Mono;

public interface PlatoRepository {

    Mono<Plato> guardar(Plato plato);

    Mono<Plato> buscarPorId(Long id);
}
