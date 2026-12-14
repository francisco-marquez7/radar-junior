package es.radarjunior.tecnologia;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tecnologias")
public class TecnologiaController {

	private final TecnologiaRepository repositorio;

	public TecnologiaController(TecnologiaRepository repositorio) {
		this.repositorio = repositorio;
	}

	@GetMapping
	@Transactional(readOnly = true)
	public List<TecnologiaRespuesta> listar() {
		return repositorio.findAllByOrderByNombre().stream()
				.map(TecnologiaRespuesta::de)
				.toList();
	}
}
