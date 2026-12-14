package es.radarjunior.oferta;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record OfertaPeticion(
		Long empresaId,
		@NotBlank @Size(max = 200) String puesto,
		@Size(max = 150) String ubicacion,
		Modalidad modalidad,
		@Positive Integer salarioMinAnual,
		@Positive Integer salarioMaxAnual,
		@Size(max = 200) String salarioTexto,
		@PositiveOrZero Integer experienciaMinMeses,
		@Size(max = 20000) String textoOriginal,
		@Size(max = 500) String url,
		LocalDate fechaPublicacion,
		@Valid List<TecnologiaPeticion> tecnologias) {

	public OfertaPeticion {
		if (tecnologias == null) {
			tecnologias = List.of();
		}
	}
}
