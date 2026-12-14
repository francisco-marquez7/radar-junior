package es.radarjunior.tecnologia;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TecnologiaRepository extends JpaRepository<Tecnologia, Long> {

	List<Tecnologia> findAllByOrderByNombre();

	Optional<Tecnologia> findByNombre(String nombre);
}
