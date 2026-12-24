package brian.plazoleta.plazoleta.model.plato;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;

public record Precio(Integer valor) {

    public Precio {
        if (valor == null) {
            throw new DatosInvalidosException("El precio es obligatorio");
        }
        if (valor <= 0) {
            throw new DatosInvalidosException("El precio debe ser un número entero mayor a 0");
        }
    }
}
