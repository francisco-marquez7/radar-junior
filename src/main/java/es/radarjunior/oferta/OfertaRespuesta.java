package es.radarjunior.oferta;

import java.time.LocalDate;
import java.util.List;

public record OfertaRespuesta(
		Long id,
		Long empresaId,
		String puesto,
		String ubicacion,
		Modalidad modalidad,
		Integer salarioMinAnual,
		Integer salarioMaxAnual,
		String salarioTexto,
		Integer experienciaMinMeses,
		String textoOriginal,
		String url,
		LocalDate fechaPublicacion,
		List<TecnologiaRespuesta> tecnologias) {

	public record TecnologiaRespuesta(Long tecnologiaId, boolean obligatoria) {
	}

	static OfertaRespuesta de(Oferta o) {
		return new OfertaRespuesta(o.getId(), o.getEmpresaId(), o.getPuesto(), o.getUbicacion(), o.getModalidad(),
				o.getSalarioMinAnual(), o.getSalarioMaxAnual(), o.getSalarioTexto(), o.getExperienciaMinMeses(),
				o.getTextoOriginal(), o.getUrl(), o.getFechaPublicacion(),
				o.getTecnologias().stream()
						.map(t -> new TecnologiaRespuesta(t.tecnologiaId(), t.obligatoria()))
						.toList());
	}
}
