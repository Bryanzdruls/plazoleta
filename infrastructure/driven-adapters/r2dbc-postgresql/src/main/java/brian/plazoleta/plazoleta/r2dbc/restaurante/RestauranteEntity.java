package brian.plazoleta.plazoleta.r2dbc.restaurante;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Table("restaurantes")
public class RestauranteEntity {

    @Id
    private Long id;

    private String nombre;

    private String nit;

    private String direccion;

    private String telefono;

    @Column("url_logo")
    private String urlLogo;

    @Column("id_propietario")
    private Long idPropietario;
}
