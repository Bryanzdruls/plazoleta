package brian.plazoleta.plazoleta.model.restaurante;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;

import java.util.regex.Pattern;

public record Telefono(String valor) {

    private static final int LARGO_MAXIMO = 13;
    private static final Pattern FORMATO = Pattern.compile("^\\+?[0-9]+$");

    public Telefono {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException("El teléfono es obligatorio");
        }
        valor = valor.trim();
        if (valor.length() > LARGO_MAXIMO) {
            throw new DatosInvalidosException("El teléfono debe tener máximo 13 caracteres");
        }
        if (!FORMATO.matcher(valor).matches()) {
            throw new DatosInvalidosException(
                    "El teléfono solo puede contener números y, opcionalmente, el símbolo + al inicio");
        }
    }
}
