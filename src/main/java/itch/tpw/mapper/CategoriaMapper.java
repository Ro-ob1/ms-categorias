package itch.tpw.mapper;

import itch.tpw.dto.CategoriaDto;
import itch.tpw.entity.Categoria;

public class CategoriaMapper {
	public static CategoriaDto mapToCategoriaDto(Categoria categoria) {
		return new CategoriaDto(
				categoria.getId(),
				categoria.getNombre(),
				categoria.getDescripcion(),
				categoria.getColorIdentificador(),
				categoria.getEstatus()
				);
	}

	public static Categoria mapToCategoria(CategoriaDto categoriaDto) {
		return new Categoria(
				categoriaDto.getId(),
				categoriaDto.getNombre(),
				categoriaDto.getDescripcion(),
				categoriaDto.getColorIdentificador(),
				categoriaDto.getEstatus()
				);
	}
}
