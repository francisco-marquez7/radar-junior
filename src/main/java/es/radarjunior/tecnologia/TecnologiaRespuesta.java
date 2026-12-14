package es.radarjunior.tecnologia;

public record TecnologiaRespuesta(Long id, String nombre, String categoria) {

	static TecnologiaRespuesta de(Tecnologia t) {
		return new TecnologiaRespuesta(t.getId(), t.getNombre(), t.getCategoria());
	}
}
