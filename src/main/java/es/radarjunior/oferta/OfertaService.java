package es.radarjunior.oferta;

import es.radarjunior.comun.UsuarioActual;
import es.radarjunior.empresa.EmpresaRepository;
import es.radarjunior.tecnologia.TecnologiaRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class OfertaService {

	private final OfertaRepository repositorio;
	private final EmpresaRepository empresas;
	private final TecnologiaRepository tecnologias;
	private final UsuarioActual usuarioActual;

	public OfertaService(OfertaRepository repositorio, EmpresaRepository empresas,
			TecnologiaRepository tecnologias, UsuarioActual usuarioActual) {
		this.repositorio = repositorio;
		this.empresas = empresas;
		this.tecnologias = tecnologias;
		this.usuarioActual = usuarioActual;
	}

	@Transactional(readOnly = true)
	public List<OfertaRespuesta> listar() {
		return repositorio.findByUsuarioIdOrderByIdDesc(usuarioActual.id()).stream()
				.map(OfertaRespuesta::de)
				.toList();
	}

	@Transactional(readOnly = true)
	public OfertaRespuesta obtener(Long id) {
		return OfertaRespuesta.de(buscar(id));
	}

	public OfertaRespuesta crear(OfertaPeticion peticion) {
		comprobar(peticion);
		Oferta oferta = new Oferta();
		oferta.setUsuarioId(usuarioActual.id());
		copiar(peticion, oferta);
		return OfertaRespuesta.de(repositorio.save(oferta));
	}

	public OfertaRespuesta actualizar(Long id, OfertaPeticion peticion) {
		Oferta oferta = buscar(id);
		comprobar(peticion);
		copiar(peticion, oferta);
		return OfertaRespuesta.de(oferta);
	}

	public void borrar(Long id) {
		repositorio.delete(buscar(id));
	}

	private Oferta buscar(Long id) {
		return repositorio.findByIdAndUsuarioId(id, usuarioActual.id())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Oferta no encontrada"));
	}

	private void comprobar(OfertaPeticion peticion) {
		if (peticion.salarioMinAnual() != null && peticion.salarioMaxAnual() != null
				&& peticion.salarioMinAnual() > peticion.salarioMaxAnual()) {
			throw peticionInvalida("El salario mínimo no puede ser mayor que el máximo");
		}
		if (peticion.empresaId() != null
				&& !empresas.existsByIdAndUsuarioId(peticion.empresaId(), usuarioActual.id())) {
			throw peticionInvalida("La empresa " + peticion.empresaId() + " no existe");
		}
		Set<Long> vistas = new HashSet<>();
		for (TecnologiaPeticion t : peticion.tecnologias()) {
			if (!vistas.add(t.tecnologiaId())) {
				throw peticionInvalida("La tecnología " + t.tecnologiaId() + " está repetida");
			}
			if (!tecnologias.existsById(t.tecnologiaId())) {
				throw peticionInvalida("La tecnología " + t.tecnologiaId() + " no existe en el catálogo");
			}
		}
	}

	private void copiar(OfertaPeticion peticion, Oferta oferta) {
		oferta.setEmpresaId(peticion.empresaId());
		oferta.setPuesto(peticion.puesto());
		oferta.setUbicacion(peticion.ubicacion());
		oferta.setModalidad(peticion.modalidad());
		oferta.setSalarioMinAnual(peticion.salarioMinAnual());
		oferta.setSalarioMaxAnual(peticion.salarioMaxAnual());
		oferta.setSalarioTexto(peticion.salarioTexto());
		oferta.setExperienciaMinMeses(peticion.experienciaMinMeses());
		oferta.setTextoOriginal(peticion.textoOriginal());
		oferta.setUrl(peticion.url());
		oferta.setFechaPublicacion(peticion.fechaPublicacion());
		oferta.getTecnologias().clear();
		for (TecnologiaPeticion t : peticion.tecnologias()) {
			oferta.getTecnologias().add(new TecnologiaDeOferta(t.tecnologiaId(), t.obligatoria()));
		}
	}

	private ResponseStatusException peticionInvalida(String mensaje) {
		return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
	}
}
