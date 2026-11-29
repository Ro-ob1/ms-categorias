package itch.tpw.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import itch.tpw.dto.CategoriaDto;
import itch.tpw.entity.Categoria;
import itch.tpw.mapper.CategoriaMapper;
import itch.tpw.repository.CategoriaRepository;
import itch.tpw.service.CategoriaService;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {

	private static final Integer ACTIVO = 1;
	private static final Integer INACTIVO = 0;

	// Letras (con acentos y enie), numeros, espacios y algunos signos
	private static final Pattern NOMBRE_VALIDO = Pattern.compile("^[\\p{L}\\p{N} .,#()/&'-]+$");
	private static final Pattern TEXTO_VALIDO = Pattern.compile("^[\\p{L}\\p{N} .,;:()\u00BF?\u00A1!\"'#%&+/_-]*$");
	private static final Pattern COLOR_VALIDO = Pattern.compile("^#[0-9a-fA-F]{6}$");

	private CategoriaRepository categoriaRepository;

	@Override
	public CategoriaDto createCategoria(CategoriaDto categoriaDto) {
		validarNombre(categoriaDto);
		String nombre = categoriaDto.getNombre().trim();


		Optional<Categoria> existente = categoriaRepository.findByNombreIgnoreCase(nombre);
		if (existente.isPresent()) {
			Categoria categoria = existente.get();
			if (ACTIVO.equals(categoria.getEstatus())) {
				throw new ResponseStatusException(
						HttpStatus.CONFLICT, "Ya existe una categoria con el nombre: " + nombre);
			}
			// Existe inactiva: se reactiva y se actualizan sus campos
			categoria.setNombre(nombre);
			categoria.setDescripcion(categoriaDto.getDescripcion());
			categoria.setColorIdentificador(colorNormalizado(categoriaDto.getColorIdentificador()));
			categoria.setEstatus(ACTIVO);
			return CategoriaMapper.mapToCategoriaDto(categoriaRepository.save(categoria));
		}

		Categoria categoria = CategoriaMapper.mapToCategoria(categoriaDto);
		categoria.setId(null);
		categoria.setNombre(nombre);
		categoria.setColorIdentificador(colorNormalizado(categoriaDto.getColorIdentificador()));
		categoria.setEstatus(ACTIVO);
		Categoria savedCategoria = categoriaRepository.save(categoria);
		return CategoriaMapper.mapToCategoriaDto(savedCategoria);
	}

	@Override
	public CategoriaDto getCategoriaById(Long id) {
		Categoria categoria = categoriaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La categoria no existe con el ID: " + id));
		return CategoriaMapper.mapToCategoriaDto(categoria);
	}

	@Override
	public List<CategoriaDto> getAllCategorias(boolean incluirInactivas) {
		// Por defecto solo las activas; con incluirInactivas tambien las de estatus 0
		List<Categoria> categorias = incluirInactivas
				? categoriaRepository.findAll()
				: categoriaRepository.findByEstatus(ACTIVO);
		return categorias.stream()
				.map(CategoriaMapper::mapToCategoriaDto)
				.collect(Collectors.toList());
	}

	@Override
	public List<CategoriaDto> buscarCategoriasPorNombre(String nombre, boolean incluirInactivas) {
		String texto = nombre.trim();
		// Por defecto solo las activas; con incluirInactivas tambien las de estatus 0
		List<Categoria> categorias = incluirInactivas
				? categoriaRepository.findByNombreContainingIgnoreCase(texto)
				: categoriaRepository.findByNombreContainingIgnoreCaseAndEstatus(texto, ACTIVO);
		return categorias.stream()
				.map(CategoriaMapper::mapToCategoriaDto)
				.collect(Collectors.toList());
	}

	@Override
	public CategoriaDto updateCategoria(Long id, CategoriaDto updateCategoria) {
		Categoria categoria = buscarActiva(id);

		validarNombre(updateCategoria);
		String nombre = updateCategoria.getNombre().trim();

		Optional<Categoria> mismoNombre = categoriaRepository.findByNombreIgnoreCase(nombre);
		if (mismoNombre.isPresent() && !mismoNombre.get().getId().equals(id)) {
			if (!ACTIVO.equals(mismoNombre.get().getEstatus())) {
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"Existe una categoria dada de baja con el nombre: " + nombre
								+ ". Registrela de nuevo (POST) para reactivarla o use otro nombre");
			}
			throw new ResponseStatusException(
					HttpStatus.CONFLICT, "Ya existe una categoria con el nombre: " + nombre);
		}

		categoria.setNombre(nombre);
		categoria.setDescripcion(updateCategoria.getDescripcion());
		categoria.setColorIdentificador(colorNormalizado(updateCategoria.getColorIdentificador()));

		Categoria updated = categoriaRepository.save(categoria);
		return CategoriaMapper.mapToCategoriaDto(updated);
	}

	@Override
	public void deleteCategoria(Long id) {
		Categoria categoria = buscarActiva(id);

		// Borrado logico: no se elimina de la base, solo cambia el estatus
		categoria.setEstatus(INACTIVO);
		categoriaRepository.save(categoria);
	}

	// Un color vacio se guarda como null
	private String colorNormalizado(String color) {
		return color == null || color.isBlank() ? null : color.trim();
	}

	// Una categoria inactiva se trata como inexistente para PUT y DELETE
	private Categoria buscarActiva(Long id) {
		Categoria categoria = categoriaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "La categoria no existe con el ID: " + id));
		if (!ACTIVO.equals(categoria.getEstatus())) {
			throw new ResponseStatusException(
					HttpStatus.NOT_FOUND, "La categoria no existe con el ID: " + id);
		}
		return categoria;
	}

	private void validarNombre(CategoriaDto categoriaDto) {
		if (categoriaDto.getNombre() == null || categoriaDto.getNombre().isBlank()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "El nombre de la categoria es obligatorio");
		}
		String nombre = categoriaDto.getNombre().trim();
		if (nombre.length() > 100) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "El nombre no debe exceder 100 caracteres");
		}
		if (!NOMBRE_VALIDO.matcher(nombre).matches()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "El nombre solo admite letras, numeros, espacios y los signos . , # ( ) / & ' -");
		}
		if (nombre.codePoints().noneMatch(Character::isLetter)) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "El nombre debe incluir al menos una letra");
		}
		String descripcion = categoriaDto.getDescripcion();
		if (descripcion != null && descripcion.length() > 255) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "La descripcion no debe exceder 255 caracteres");
		}
		if (descripcion != null && !TEXTO_VALIDO.matcher(descripcion).matches()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "La descripcion contiene caracteres no permitidos");
		}
		String color = categoriaDto.getColorIdentificador();
		if (color != null && !color.isBlank() && !COLOR_VALIDO.matcher(color).matches()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST, "El color debe tener el formato #RRGGBB, por ejemplo #2a5bd7");
		}
	}
}
