package brian.plazoleta.plazoleta.r2dbc.restaurante;

import brian.plazoleta.plazoleta.model.restaurante.Nit;
import brian.plazoleta.plazoleta.model.restaurante.NombreRestaurante;
import brian.plazoleta.plazoleta.model.restaurante.Restaurante;
import brian.plazoleta.plazoleta.model.restaurante.Telefono;

public final class RestauranteEntityMapper {

    private RestauranteEntityMapper() {
    }

    public static RestauranteEntity aEntidad(Restaurante restaurante) {
        return RestauranteEntity.builder()
                .id(restaurante.getId())
                .nombre(restaurante.getNombre().valor())
                .nit(restaurante.getNit().valor())
                .direccion(restaurante.getDireccion())
                .telefono(restaurante.getTelefono().valor())
                .urlLogo(restaurante.getUrlLogo())
                .idPropietario(restaurante.getIdPropietario())
                .build();
    }

    public static Restaurante aDominio(RestauranteEntity entidad) {
        return Restaurante.builder()
                .id(entidad.getId())
                .nombre(new NombreRestaurante(entidad.getNombre()))
                .nit(new Nit(entidad.getNit()))
                .direccion(entidad.getDireccion())
                .telefono(new Telefono(entidad.getTelefono()))
                .urlLogo(entidad.getUrlLogo())
                .idPropietario(entidad.getIdPropietario())
                .build();
    }
}
