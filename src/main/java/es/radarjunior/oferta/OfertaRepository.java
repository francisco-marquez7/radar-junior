package es.radarjunior.oferta;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {

	List<Oferta> findByUsuarioIdOrderByIdDesc(Long usuarioId);

	Optional<Oferta> findByIdAndUsuarioId(Long id, Long usuarioId);

	boolean existsByIdAndUsuarioId(Long id, Long usuarioId);
}
