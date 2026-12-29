package brian.plazoleta.plazoleta.r2dbc.plato;

import brian.plazoleta.plazoleta.model.plato.Plato;
import brian.plazoleta.plazoleta.model.plato.gateways.PlatoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class PlatoRepositoryAdapter implements PlatoRepository {

    private final PlatoReactiveRepository repository;

    @Override
    public Mono<Plato> guardar(Plato plato) {
        return repository.save(PlatoEntityMapper.aEntidad(plato))
                .map(PlatoEntityMapper::aDominio);
    }

    @Override
    public Mono<Plato> buscarPorId(Long id) {
        return repository.findById(id)
                .map(PlatoEntityMapper::aDominio);
    }
}
