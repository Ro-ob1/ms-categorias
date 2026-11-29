package itch.tpw.service;

import java.util.List;

import itch.tpw.dto.CategoriaDto;

public interface CategoriaService {
	CategoriaDto createCategoria(CategoriaDto categoriaDto);

	CategoriaDto getCategoriaById(Long id);

	List<CategoriaDto> getAllCategorias(boolean incluirInactivas);

	List<CategoriaDto> buscarCategoriasPorNombre(String nombre, boolean incluirInactivas);

	CategoriaDto updateCategoria(Long id, CategoriaDto updateCategoria);

	void deleteCategoria(Long id);
}
