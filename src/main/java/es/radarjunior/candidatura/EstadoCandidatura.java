package es.radarjunior.candidatura;

import java.util.List;

public enum EstadoCandidatura {
	GUARDADA, ENVIADA, EN_PROCESO, ENTREVISTA, OFERTA, DESCARTADA;

	// Estados a los que se puede pasar desde este. OFERTA y DESCARTADA son finales.
	public List<EstadoCandidatura> permitidos() {
		return switch (this) {
			case GUARDADA -> List.of(ENVIADA, DESCARTADA);
			case ENVIADA -> List.of(EN_PROCESO, ENTREVISTA, DESCARTADA);
			case EN_PROCESO -> List.of(ENTREVISTA, DESCARTADA);
			case ENTREVISTA -> List.of(EN_PROCESO, OFERTA, DESCARTADA);
			case OFERTA, DESCARTADA -> List.of();
		};
	}

	public boolean puedePasarA(EstadoCandidatura destino) {
		return permitidos().contains(destino);
	}
}
