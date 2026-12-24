package brian.plazoleta.plazoleta.api.mapper;

import brian.plazoleta.plazoleta.api.dto.CrearRestauranteRequest;
import brian.plazoleta.plazoleta.api.dto.RestauranteResponse;
import brian.plazoleta.plazoleta.model.restaurante.Nit;
import brian.plazoleta.plazoleta.model.restaurante.NombreRestaurante;
import brian.plazoleta.plazoleta.model.restaurante.Restaurante;
import brian.plazoleta.plazoleta.model.restaurante.Telefono;

public final class RestauranteDtoMapper {

    private RestauranteDtoMapper() {
    }

    public static Restaurante aDominio(CrearRestauranteRequest solicitud) {
        return Restaurante.builder()
                .nombre(new NombreRestaurante(solicitud.nombre()))
                .nit(new Nit(solicitud.nit()))
                .direccion(solicitud.direccion())
                .telefono(new Telefono(solicitud.telefono()))
                .urlLogo(solicitud.urlLogo())
                .idPropietario(solicitud.idPropietario())
                .build();
    }

    public static RestauranteResponse aRespuesta(Restaurante restaurante) {
        return new RestauranteResponse(
                restaurante.getId(),
                restaurante.getNombre().valor(),
                restaurante.getNit().valor(),
                restaurante.getDireccion(),
                restaurante.getTelefono().valor(),
                restaurante.getUrlLogo(),
                restaurante.getIdPropietario());
    }
}
