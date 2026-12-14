package es.radarjunior.oferta;

import jakarta.persistence.Embeddable;

@Embeddable
public record TecnologiaDeOferta(Long tecnologiaId, boolean obligatoria) {
}
