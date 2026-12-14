package es.radarjunior.oferta;

import jakarta.validation.constraints.NotNull;

public record TecnologiaPeticion(@NotNull Long tecnologiaId, boolean obligatoria) {
}
