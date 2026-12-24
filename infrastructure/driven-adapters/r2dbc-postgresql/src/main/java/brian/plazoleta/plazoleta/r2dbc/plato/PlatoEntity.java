package brian.plazoleta.plazoleta.r2dbc.plato;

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
@Table("platos")
public class PlatoEntity {

    @Id
    private Long id;

    private String nombre;

    private Integer precio;

    private String descripcion;

    @Column("url_imagen")
    private String urlImagen;

    @Column("id_categoria")
    private Long idCategoria;

    @Column("id_restaurante")
    private Long idRestaurante;

    private Boolean activo;
}
