package itch.tpw.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import itch.tpw.dto.CategoriaDto;
import itch.tpw.service.CategoriaService;
import lombok.AllArgsConstructor;

@RestController
// @CrossOrigin("*") (29 nov 2026) El CORS se configura en config/CorsConfig con la variable CORS_ORIGENES
@AllArgsConstructor
@RequestMapping("/api/v1/categorias")
public class CategoriaController {
	private CategoriaService categoriaService;

	@PostMapping
	public ResponseEntity<CategoriaDto> createCategoria(@RequestBody CategoriaDto categoriaDto) {
		CategoriaDto saved = categoriaService.createCategoria(categoriaDto);
		return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	@GetMapping("{id}")
	public ResponseEntity<CategoriaDto> getCategoriaById(@PathVariable("id") Long id) {
		return ResponseEntity.ok(categoriaService.getCategoriaById(id));
	}

	// Con todas=true tambien salen las inactivas, pero solo para un ADMINISTRADOR
	@GetMapping
	public ResponseEntity<List<CategoriaDto>> getAllCategorias(
			@RequestParam(name = "todas", defaultValue = "false") boolean todas,
			@AuthenticationPrincipal Jwt jwt) {
		return ResponseEntity.ok(categoriaService.getAllCategorias(puedeVerInactivas(todas, jwt)));
	}

	// Busqueda por nombre: las categorias cuyo nombre contiene el texto
	@GetMapping("buscar/{nombre}")
	public ResponseEntity<List<CategoriaDto>> buscarCategoriasPorNombre(
			@PathVariable("nombre") String nombre,
			@RequestParam(name = "todas", defaultValue = "false") boolean todas,
			@AuthenticationPrincipal Jwt jwt) {
		return ResponseEntity.ok(categoriaService.buscarCategoriasPorNombre(nombre, puedeVerInactivas(todas, jwt)));
	}

	private boolean puedeVerInactivas(boolean todas, Jwt jwt) {
		return todas && jwt != null && "ADMINISTRADOR".equals(jwt.getClaimAsString("rol"));
	}

	@PutMapping("{id}")
	public ResponseEntity<CategoriaDto> updateCategoria(
			@PathVariable("id") Long id,
			@RequestBody CategoriaDto updateCategoria) {
		return ResponseEntity.ok(categoriaService.updateCategoria(id, updateCategoria));
	}

	// Borrado logico: responde 200 con un mensaje de texto, como los DELETE de las practicas
	@DeleteMapping("{id}")
	public ResponseEntity<String> deleteCategoria(@PathVariable("id") Long id) {
		categoriaService.deleteCategoria(id);
		return ResponseEntity.ok("Categoria eliminada correctamente con el ID: " + id);
		//return ResponseEntity.noContent().build();
	}
}
