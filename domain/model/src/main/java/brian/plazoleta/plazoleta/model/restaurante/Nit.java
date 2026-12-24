package brian.plazoleta.plazoleta.model.restaurante;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;

import java.util.regex.Pattern;

public record Nit(String valor) {

    private static final int LARGO_MAXIMO = 20;
    private static final Pattern FORMATO = Pattern.compile("^[0-9]+$");

    public Nit {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException("El NIT es obligatorio");
        }
        valor = valor.trim();
        if (valor.length() > LARGO_MAXIMO) {
            throw new DatosInvalidosException("El NIT debe tener máximo 20 dígitos");
        }
        if (!FORMATO.matcher(valor).matches()) {
            throw new DatosInvalidosException("El NIT debe ser únicamente numérico");
        }
    }
}
