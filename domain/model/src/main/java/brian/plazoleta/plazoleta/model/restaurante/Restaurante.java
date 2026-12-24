package brian.plazoleta.plazoleta.model.restaurante;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import lombok.Builder;
import lombok.Getter;

@Getter
public class Restaurante {

    private static final int LARGO_MAXIMO_DIRECCION = 200;
    private static final int LARGO_MAXIMO_URL_LOGO = 500;

    private final Long id;
    private final NombreRestaurante nombre;
    private final Nit nit;
    private final String direccion;
    private final Telefono telefono;
    private final String urlLogo;
    private final Long idPropietario;

    @Builder(toBuilder = true)
    public Restaurante(Long id, NombreRestaurante nombre, Nit nit, String direccion, Telefono telefono,
                       String urlLogo, Long idPropietario) {
        this.id = id;
        this.nombre = exigirValor(nombre, "El nombre del restaurante es obligatorio");
        this.nit = exigirValor(nit, "El NIT es obligatorio");
        this.direccion = exigirTexto(direccion, "La dirección es obligatoria",
                LARGO_MAXIMO_DIRECCION, "La dirección debe tener máximo 200 caracteres");
        this.telefono = exigirValor(telefono, "El teléfono es obligatorio");
        this.urlLogo = exigirTexto(urlLogo, "La URL del logo es obligatoria",
                LARGO_MAXIMO_URL_LOGO, "La URL del logo debe tener máximo 500 caracteres");
        this.idPropietario = exigirIdPropietario(idPropietario);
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

    private static <T> T exigirValor(T valor, String mensaje) {
        if (valor == null) {
            throw new DatosInvalidosException(mensaje);
        }
        return valor;
    }

    private static Long exigirIdPropietario(Long idPropietario) {
        if (idPropietario == null) {
            throw new DatosInvalidosException("El id del propietario es obligatorio");
        }
        if (idPropietario <= 0) {
            throw new DatosInvalidosException("El id del propietario debe ser un número positivo");
        }
        return idPropietario;
    }
}
