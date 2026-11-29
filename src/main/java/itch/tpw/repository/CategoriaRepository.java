package itch.tpw.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import itch.tpw.entity.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

	List<Categoria> findByEstatus(Integer estatus);

	Optional<Categoria> findByNombreIgnoreCase(String nombre);

	// Busqueda: el nombre contiene el texto, sin importar mayusculas
	List<Categoria> findByNombreContainingIgnoreCase(String nombre);

	List<Categoria> findByNombreContainingIgnoreCaseAndEstatus(String nombre, Integer estatus);
}
