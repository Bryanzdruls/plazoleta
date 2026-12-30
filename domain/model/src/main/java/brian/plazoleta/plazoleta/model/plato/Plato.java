package brian.plazoleta.plazoleta.model.plato;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import lombok.Builder;
import lombok.Getter;

@Getter
public class Plato {

    private static final int LARGO_MAXIMO_NOMBRE = 100;
    private static final int LARGO_MAXIMO_DESCRIPCION = 500;
    private static final int LARGO_MAXIMO_URL_IMAGEN = 500;

    private final Long id;
    private final String nombre;
    private final Precio precio;
    private final String descripcion;
    private final String urlImagen;
    private final Long idCategoria;
    private final Long idRestaurante;
    private final boolean activo;

    @Builder(toBuilder = true)
    public Plato(Long id, String nombre, Precio precio, String descripcion, String urlImagen,
                 Long idCategoria, Long idRestaurante, boolean activo) {
        this.id = id;
        this.nombre = exigirTexto(nombre, "El nombre del plato es obligatorio",
                LARGO_MAXIMO_NOMBRE, "El nombre del plato debe tener máximo 100 caracteres");
        if (precio == null) {
            throw new DatosInvalidosException("El precio es obligatorio");
        }
        this.precio = precio;
        this.descripcion = exigirTexto(descripcion, "La descripción es obligatoria",
                LARGO_MAXIMO_DESCRIPCION, "La descripción debe tener máximo 500 caracteres");
        this.urlImagen = exigirTexto(urlImagen, "La URL de la imagen es obligatoria",
                LARGO_MAXIMO_URL_IMAGEN, "La URL de la imagen debe tener máximo 500 caracteres");
        this.idCategoria = exigirId(idCategoria, "El id de la categoría es obligatorio",
                "El id de la categoría debe ser un número positivo");
        this.idRestaurante = exigirId(idRestaurante, "El id del restaurante es obligatorio",
                "El id del restaurante debe ser un número positivo");
        this.activo = activo;
    }

    public Plato modificar(Precio nuevoPrecio, String nuevaDescripcion) {
        return toBuilder()
                .precio(nuevoPrecio != null ? nuevoPrecio : precio)
                .descripcion(nuevaDescripcion != null ? nuevaDescripcion : descripcion)
                .build();
    }

    private static String exigirTexto(String valor, String mensajeVacio, int largoMaximo, String mensajeLargo) {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException(mensajeVacio);
        }
        String texto = valor.trim();
        if (texto.length() > largoMaximo) {
            throw new DatosInvalidosException(mensajeLargo);
        }
        return texto;
    }

    private static Long exigirId(Long valor, String mensajeNulo, String mensajeNoPositivo) {
        if (valor == null) {
            throw new DatosInvalidosException(mensajeNulo);
        }
        if (valor <= 0) {
            throw new DatosInvalidosException(mensajeNoPositivo);
        }
        return valor;
    }
}
