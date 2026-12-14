package es.radarjunior.empresa;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmpresaPeticion(
		@NotBlank @Size(max = 150) String nombre,
		@Size(max = 255) String web,
		@Size(max = 100) String sector,
		@Size(max = 100) String ciudad) {
}
