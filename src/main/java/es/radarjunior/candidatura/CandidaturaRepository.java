package es.radarjunior.candidatura;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

	List<Candidatura> findByUsuarioIdOrderByIdDesc(Long usuarioId);

	List<Candidatura> findByUsuarioIdAndEstadoOrderByIdDesc(Long usuarioId, EstadoCandidatura estado);

	Optional<Candidatura> findByIdAndUsuarioId(Long id, Long usuarioId);

	boolean existsByOfertaId(Long ofertaId);
}
