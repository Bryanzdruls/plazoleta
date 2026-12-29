package brian.plazoleta.plazoleta.api.mapper;

import brian.plazoleta.plazoleta.api.dto.CrearPlatoRequest;
import brian.plazoleta.plazoleta.api.dto.ModificarPlatoRequest;
import brian.plazoleta.plazoleta.api.dto.PlatoResponse;
import brian.plazoleta.plazoleta.model.plato.Plato;
import brian.plazoleta.plazoleta.model.plato.Precio;

public final class PlatoDtoMapper {

    private PlatoDtoMapper() {
    }

    public static Plato aDominio(CrearPlatoRequest solicitud) {
        return Plato.builder()
                .nombre(solicitud.nombre())
                .precio(Precio.desde(solicitud.precio()))
                .descripcion(solicitud.descripcion())
                .urlImagen(solicitud.urlImagen())
                .idCategoria(solicitud.idCategoria())
                .idRestaurante(solicitud.idRestaurante())
                .activo(true)
                .build();
    }

    public static Precio aPrecio(ModificarPlatoRequest solicitud) {
        return solicitud.precio() == null ? null : Precio.desde(solicitud.precio());
    }

    public static PlatoResponse aRespuesta(Plato plato) {
        return new PlatoResponse(
                plato.getId(),
                plato.getNombre(),
                plato.getPrecio().valor(),
                plato.getDescripcion(),
                plato.getUrlImagen(),
                plato.getIdCategoria(),
                plato.getIdRestaurante(),
                plato.isActivo());
    }
}
