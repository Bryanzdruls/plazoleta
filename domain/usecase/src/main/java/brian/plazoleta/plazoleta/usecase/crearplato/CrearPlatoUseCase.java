package brian.plazoleta.plazoleta.usecase.crearplato;

import brian.plazoleta.plazoleta.model.categoria.gateways.CategoriaRepository;
import brian.plazoleta.plazoleta.model.exception.AccesoDenegadoException;
import brian.plazoleta.plazoleta.model.exception.CategoriaNoValidaException;
import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import brian.plazoleta.plazoleta.model.exception.RestauranteNoEncontradoException;
import brian.plazoleta.plazoleta.model.plato.Plato;
import brian.plazoleta.plazoleta.model.plato.gateways.PlatoRepository;
import brian.plazoleta.plazoleta.model.restaurante.gateways.RestauranteRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class CrearPlatoUseCase {

    private final PlatoRepository platoRepository;
    private final RestauranteRepository restauranteRepository;
    private final CategoriaRepository categoriaRepository;

    public Mono<Plato> crear(Plato plato, Long idPropietario) {
        if (plato == null) {
            return Mono.error(new DatosInvalidosException("Los datos del plato son obligatorios"));
        }
        if (idPropietario == null) {
            return Mono.error(new AccesoDenegadoException("No se pudo identificar al propietario"));
        }
        return validarRestauranteDelPropietario(plato, idPropietario)
                .flatMap(this::validarCategoria)
                .map(validado -> validado.toBuilder().id(null).activo(true).build())
                .flatMap(platoRepository::guardar);
    }

    private Mono<Plato> validarRestauranteDelPropietario(Plato plato, Long idPropietario) {
        return restauranteRepository.buscarPorId(plato.getIdRestaurante())
                .switchIfEmpty(Mono.error(() -> new RestauranteNoEncontradoException(
                        "No existe un restaurante con el id " + plato.getIdRestaurante())))
                .flatMap(restaurante -> idPropietario.equals(restaurante.getIdPropietario())
                        ? Mono.just(plato)
                        : Mono.error(new AccesoDenegadoException(
                                "Solo el propietario del restaurante puede crear sus platos")));
    }

    private Mono<Plato> validarCategoria(Plato plato) {
        return categoriaRepository.existePorId(plato.getIdCategoria())
                .flatMap(existe -> Boolean.TRUE.equals(existe)
                        ? Mono.just(plato)
                        : Mono.error(new CategoriaNoValidaException(
                                "No existe una categoría con el id " + plato.getIdCategoria())));
    }
}
