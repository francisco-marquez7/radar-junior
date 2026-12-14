package es.radarjunior.candidatura;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {

	// Por id y no por fecha: dos cambios en la misma transacción tienen la misma fecha.
	List<HistorialEstado> findByCandidaturaIdOrderById(Long candidaturaId);
}
