package itch.tpw.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaDto {

	private Long id;
	private String nombre;
	private String descripcion;
	private String colorIdentificador;
	private Integer estatus;
}
