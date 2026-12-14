package es.radarjunior.candidatura;

import static es.radarjunior.candidatura.EstadoCandidatura.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EstadoCandidaturaTest {

	private static final Map<EstadoCandidatura, List<EstadoCandidatura>> PERMITIDAS = Map.of(
			GUARDADA, List.of(ENVIADA, DESCARTADA),
			ENVIADA, List.of(EN_PROCESO, ENTREVISTA, DESCARTADA),
			EN_PROCESO, List.of(ENTREVISTA, DESCARTADA),
			ENTREVISTA, List.of(EN_PROCESO, OFERTA, DESCARTADA),
			OFERTA, List.of(),
			DESCARTADA, List.of());

	@Test
	void recorreTodasLasTransiciones() {
		for (EstadoCandidatura origen : values()) {
			for (EstadoCandidatura destino : values()) {
				boolean esperado = PERMITIDAS.get(origen).contains(destino);
				assertThat(origen.puedePasarA(destino))
						.as("%s -> %s", origen, destino)
						.isEqualTo(esperado);
			}
		}
	}

	@Test
	void permitidosCoincideConLasTransiciones() {
		for (EstadoCandidatura origen : values()) {
			assertThat(origen.permitidos()).containsExactlyElementsOf(PERMITIDAS.get(origen));
		}
	}
}
