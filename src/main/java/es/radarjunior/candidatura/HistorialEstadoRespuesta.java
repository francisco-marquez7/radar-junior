package es.radarjunior.candidatura;

import java.time.OffsetDateTime;

public record HistorialEstadoRespuesta(
		Long id,
		EstadoCandidatura estadoAnterior,
		EstadoCandidatura estadoNuevo,
		OffsetDateTime fecha) {

	static HistorialEstadoRespuesta de(HistorialEstado h) {
		return new HistorialEstadoRespuesta(h.getId(), h.getEstadoAnterior(), h.getEstadoNuevo(), h.getFecha());
	}
}
