package brian.plazoleta.plazoleta.model.restaurante;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;

import java.util.regex.Pattern;

public record NombreRestaurante(String valor) {

    private static final int LARGO_MAXIMO = 100;
    private static final Pattern SOLO_NUMEROS = Pattern.compile("^[0-9\\s]+$");

    public NombreRestaurante {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException("El nombre del restaurante es obligatorio");
        }
        valor = valor.trim();
        if (valor.length() > LARGO_MAXIMO) {
            throw new DatosInvalidosException("El nombre del restaurante debe tener máximo 100 caracteres");
        }
        if (SOLO_NUMEROS.matcher(valor).matches()) {
            throw new DatosInvalidosException("El nombre del restaurante no puede contener solo números");
        }
    }
}
