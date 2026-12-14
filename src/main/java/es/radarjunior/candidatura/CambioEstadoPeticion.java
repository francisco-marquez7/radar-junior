package es.radarjunior.candidatura;

import jakarta.validation.constraints.NotNull;

public record CambioEstadoPeticion(@NotNull EstadoCandidatura estado) {
}
