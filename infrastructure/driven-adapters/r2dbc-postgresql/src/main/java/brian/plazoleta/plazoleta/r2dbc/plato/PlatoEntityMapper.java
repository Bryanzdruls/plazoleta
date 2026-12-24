package brian.plazoleta.plazoleta.r2dbc.plato;

import brian.plazoleta.plazoleta.model.plato.Plato;
import brian.plazoleta.plazoleta.model.plato.Precio;

public final class PlatoEntityMapper {

    private PlatoEntityMapper() {
    }

    public static PlatoEntity aEntidad(Plato plato) {
        return PlatoEntity.builder()
                .id(plato.getId())
                .nombre(plato.getNombre())
                .precio(plato.getPrecio().valor())
                .descripcion(plato.getDescripcion())
                .urlImagen(plato.getUrlImagen())
                .idCategoria(plato.getIdCategoria())
                .idRestaurante(plato.getIdRestaurante())
                .activo(plato.isActivo())
                .build();
    }

    public static Plato aDominio(PlatoEntity entidad) {
        return Plato.builder()
                .id(entidad.getId())
                .nombre(entidad.getNombre())
                .precio(new Precio(entidad.getPrecio()))
                .descripcion(entidad.getDescripcion())
                .urlImagen(entidad.getUrlImagen())
                .idCategoria(entidad.getIdCategoria())
                .idRestaurante(entidad.getIdRestaurante())
                .activo(Boolean.TRUE.equals(entidad.getActivo()))
                .build();
    }
}
