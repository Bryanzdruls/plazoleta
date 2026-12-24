package brian.plazoleta.plazoleta.r2dbc.categoria;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Table("categorias")
public class CategoriaEntity {

    @Id
    private Long id;

    private String nombre;

    private String descripcion;
}
