package es.radarjunior.candidatura;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/candidaturas")
public class CandidaturaController {

	private final CandidaturaService servicio;

	public CandidaturaController(CandidaturaService servicio) {
		this.servicio = servicio;
	}

	@GetMapping
	public List<CandidaturaRespuesta> listar(@RequestParam(required = false) EstadoCandidatura estado) {
		return servicio.listar(estado);
	}

	@GetMapping("/{id}")
	public CandidaturaRespuesta obtener(@PathVariable Long id) {
		return servicio.obtener(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CandidaturaRespuesta crear(@Valid @RequestBody NuevaCandidaturaPeticion peticion) {
		return servicio.crear(peticion);
	}

	@PutMapping("/{id}")
	public CandidaturaRespuesta actualizar(@PathVariable Long id, @Valid @RequestBody CandidaturaPeticion peticion) {
		return servicio.actualizar(id, peticion);
	}

	@PatchMapping("/{id}/estado")
	public CandidaturaRespuesta cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoPeticion peticion) {
		return servicio.cambiarEstado(id, peticion);
	}

	@GetMapping("/{id}/historial")
	public List<HistorialEstadoRespuesta> historial(@PathVariable Long id) {
		return servicio.historial(id);
	}
}
