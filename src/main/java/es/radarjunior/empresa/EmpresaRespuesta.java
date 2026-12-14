package es.radarjunior.empresa;

public record EmpresaRespuesta(Long id, String nombre, String web, String sector, String ciudad) {

	static EmpresaRespuesta de(Empresa e) {
		return new EmpresaRespuesta(e.getId(), e.getNombre(), e.getWeb(), e.getSector(), e.getCiudad());
	}
}
