package brian.plazoleta.plazoleta.usecase.crearrestaurante;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import brian.plazoleta.plazoleta.model.exception.PropietarioNoValidoException;
import brian.plazoleta.plazoleta.model.exception.RestauranteYaExisteException;
import brian.plazoleta.plazoleta.model.restaurante.Restaurante;
import brian.plazoleta.plazoleta.model.restaurante.gateways.RestauranteRepository;
import brian.plazoleta.plazoleta.model.usuario.Rol;
import brian.plazoleta.plazoleta.model.usuario.gateways.UsuarioGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class CrearRestauranteUseCase {

    private final RestauranteRepository restauranteRepository;
    private final UsuarioGateway usuarioGateway;

    public Mono<Restaurante> crear(Restaurante restaurante) {
        if (restaurante == null) {
            return Mono.error(new DatosInvalidosException("Los datos del restaurante son obligatorios"));
        }
        return validarNitDisponible(restaurante)
                .flatMap(this::validarPropietario)
                .map(validado -> validado.toBuilder().id(null).build())
                .flatMap(restauranteRepository::guardar);
    }

    private Mono<Restaurante> validarNitDisponible(Restaurante restaurante) {
        return restauranteRepository.existePorNit(restaurante.getNit())
                .flatMap(existe -> Boolean.TRUE.equals(existe)
                        ? Mono.error(new RestauranteYaExisteException("Ya existe un restaurante con ese NIT"))
                        : Mono.just(restaurante));
    }

    private Mono<Restaurante> validarPropietario(Restaurante restaurante) {
        Long idPropietario = restaurante.getIdPropietario();
        return usuarioGateway.consultarRol(idPropietario)
                .switchIfEmpty(Mono.error(() -> new PropietarioNoValidoException(
                        "No existe un usuario con el id " + idPropietario)))
                .flatMap(rol -> rol == Rol.PROPIETARIO
                        ? Mono.just(restaurante)
                        : Mono.error(new PropietarioNoValidoException(
                                "El usuario con id " + idPropietario + " no tiene el rol propietario")));
    }
}
