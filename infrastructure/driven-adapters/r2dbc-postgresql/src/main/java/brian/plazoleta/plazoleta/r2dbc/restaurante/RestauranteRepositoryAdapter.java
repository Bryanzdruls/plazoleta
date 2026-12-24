package brian.plazoleta.plazoleta.r2dbc.restaurante;

import brian.plazoleta.plazoleta.model.exception.RestauranteYaExisteException;
import brian.plazoleta.plazoleta.model.restaurante.Nit;
import brian.plazoleta.plazoleta.model.restaurante.Restaurante;
import brian.plazoleta.plazoleta.model.restaurante.gateways.RestauranteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class RestauranteRepositoryAdapter implements RestauranteRepository {

    private final RestauranteReactiveRepository repository;

    @Override
    public Mono<Restaurante> guardar(Restaurante restaurante) {
        return repository.save(RestauranteEntityMapper.aEntidad(restaurante))
                .map(RestauranteEntityMapper::aDominio)
                .onErrorMap(DuplicateKeyException.class,
                        error -> new RestauranteYaExisteException("Ya existe un restaurante con ese NIT"));
    }

    @Override
    public Mono<Restaurante> buscarPorId(Long id) {
        return repository.findById(id)
                .map(RestauranteEntityMapper::aDominio);
    }

    @Override
    public Mono<Boolean> existePorNit(Nit nit) {
        return repository.existeNit(nit.valor());
    }
}
