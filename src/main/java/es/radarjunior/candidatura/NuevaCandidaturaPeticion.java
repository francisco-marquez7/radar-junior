package es.radarjunior.candidatura;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record NuevaCandidaturaPeticion(
		@NotNull Long ofertaId,
		@Size(max = 200) String contacto,
		String notas,
		@Size(max = 300) String proximoPaso,
		LocalDate fechaProximoPaso,
		LocalDate fechaEnvio) {
}
