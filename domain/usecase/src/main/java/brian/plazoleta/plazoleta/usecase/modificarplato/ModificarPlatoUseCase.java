package brian.plazoleta.plazoleta.usecase.modificarplato;

import brian.plazoleta.plazoleta.model.exception.AccesoDenegadoException;
import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import brian.plazoleta.plazoleta.model.exception.PlatoNoEncontradoException;
import brian.plazoleta.plazoleta.model.exception.RestauranteNoEncontradoException;
import brian.plazoleta.plazoleta.model.plato.Plato;
import brian.plazoleta.plazoleta.model.plato.Precio;
import brian.plazoleta.plazoleta.model.plato.gateways.PlatoRepository;
import brian.plazoleta.plazoleta.model.restaurante.gateways.RestauranteRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ModificarPlatoUseCase {

    private final PlatoRepository platoRepository;
    private final RestauranteRepository restauranteRepository;

    public Mono<Plato> modificar(Long idPlato, Precio nuevoPrecio, String nuevaDescripcion, Long idPropietario) {
        if (idPlato == null || idPlato <= 0) {
            return Mono.error(new DatosInvalidosException("El id del plato debe ser un número positivo"));
        }
        if (nuevoPrecio == null && nuevaDescripcion == null) {
            return Mono.error(new DatosInvalidosException("Debes enviar el precio, la descripción o ambos"));
        }
        if (idPropietario == null) {
            return Mono.error(new AccesoDenegadoException("No se pudo identificar al propietario"));
        }
        return platoRepository.buscarPorId(idPlato)
                .switchIfEmpty(Mono.error(() -> new PlatoNoEncontradoException(
                        "No existe un plato con el id " + idPlato)))
                .flatMap(plato -> validarRestauranteDelPropietario(plato, idPropietario))
                .map(plato -> plato.modificar(nuevoPrecio, nuevaDescripcion))
                .flatMap(platoRepository::guardar);
    }

    private Mono<Plato> validarRestauranteDelPropietario(Plato plato, Long idPropietario) {
        return restauranteRepository.buscarPorId(plato.getIdRestaurante())
                .switchIfEmpty(Mono.error(() -> new RestauranteNoEncontradoException(
                        "No existe un restaurante con el id " + plato.getIdRestaurante())))
                .flatMap(restaurante -> idPropietario.equals(restaurante.getIdPropietario())
                        ? Mono.just(plato)
                        : Mono.error(new AccesoDenegadoException(
                                "Solo el propietario del restaurante puede modificar sus platos")));
    }
}
