package es.radarjunior.empresa;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

	List<Empresa> findByUsuarioIdOrderByNombre(Long usuarioId);

	Optional<Empresa> findByIdAndUsuarioId(Long id, Long usuarioId);

	boolean existsByIdAndUsuarioId(Long id, Long usuarioId);

	boolean existsByUsuarioIdAndNombre(Long usuarioId, String nombre);

	boolean existsByUsuarioIdAndNombreAndIdNot(Long usuarioId, String nombre, Long id);
}
