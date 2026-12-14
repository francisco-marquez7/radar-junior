package es.radarjunior.candidatura;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CandidaturaPeticion(
		@Size(max = 200) String contacto,
		String notas,
		@Size(max = 300) String proximoPaso,
		LocalDate fechaProximoPaso,
		LocalDate fechaEnvio) {
}
