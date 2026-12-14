package es.radarjunior.empresa;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

	private final EmpresaService servicio;

	public EmpresaController(EmpresaService servicio) {
		this.servicio = servicio;
	}

	@GetMapping
	public List<EmpresaRespuesta> listar() {
		return servicio.listar();
	}

	@GetMapping("/{id}")
	public EmpresaRespuesta obtener(@PathVariable Long id) {
		return servicio.obtener(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public EmpresaRespuesta crear(@Valid @RequestBody EmpresaPeticion peticion) {
		return servicio.crear(peticion);
	}

	@PutMapping("/{id}")
	public EmpresaRespuesta actualizar(@PathVariable Long id, @Valid @RequestBody EmpresaPeticion peticion) {
		return servicio.actualizar(id, peticion);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void borrar(@PathVariable Long id) {
		servicio.borrar(id);
	}
}
