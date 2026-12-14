package es.radarjunior.candidatura;

import java.time.LocalDate;

public record CandidaturaRespuesta(
		Long id,
		Long ofertaId,
		EstadoCandidatura estado,
		LocalDate fechaEnvio,
		String contacto,
		String notas,
		String proximoPaso,
		LocalDate fechaProximoPaso) {

	static CandidaturaRespuesta de(Candidatura c) {
		return new CandidaturaRespuesta(c.getId(), c.getOfertaId(), c.getEstado(), c.getFechaEnvio(),
				c.getContacto(), c.getNotas(), c.getProximoPaso(), c.getFechaProximoPaso());
	}
}
