package es.radarjunior.candidatura;

import es.radarjunior.comun.UsuarioActual;
import es.radarjunior.oferta.OfertaRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CandidaturaService {

	private final CandidaturaRepository repositorio;
	private final HistorialEstadoRepository historiales;
	private final OfertaRepository ofertas;
	private final UsuarioActual usuarioActual;

	public CandidaturaService(CandidaturaRepository repositorio, HistorialEstadoRepository historiales,
			OfertaRepository ofertas, UsuarioActual usuarioActual) {
		this.repositorio = repositorio;
		this.historiales = historiales;
		this.ofertas = ofertas;
		this.usuarioActual = usuarioActual;
	}

	@Transactional(readOnly = true)
	public List<CandidaturaRespuesta> listar(EstadoCandidatura estado) {
		List<Candidatura> candidaturas = estado == null
				? repositorio.findByUsuarioIdOrderByIdDesc(usuarioActual.id())
				: repositorio.findByUsuarioIdAndEstadoOrderByIdDesc(usuarioActual.id(), estado);
		return candidaturas.stream().map(CandidaturaRespuesta::de).toList();
	}

	@Transactional(readOnly = true)
	public CandidaturaRespuesta obtener(Long id) {
		return CandidaturaRespuesta.de(buscar(id));
	}

	public CandidaturaRespuesta crear(NuevaCandidaturaPeticion peticion) {
		if (!ofertas.existsByIdAndUsuarioId(peticion.ofertaId(), usuarioActual.id())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La oferta " + peticion.ofertaId() + " no existe");
		}
		if (repositorio.existsByOfertaId(peticion.ofertaId())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "La oferta " + peticion.ofertaId() + " ya tiene candidatura");
		}
		Candidatura candidatura = new Candidatura();
		candidatura.setUsuarioId(usuarioActual.id());
		candidatura.setOfertaId(peticion.ofertaId());
		copiar(new CandidaturaPeticion(peticion.contacto(), peticion.notas(), peticion.proximoPaso(),
				peticion.fechaProximoPaso(), peticion.fechaEnvio()), candidatura);
		return CandidaturaRespuesta.de(repositorio.save(candidatura));
	}

	// Ni el estado ni la oferta se cambian por aquí.
	public CandidaturaRespuesta actualizar(Long id, CandidaturaPeticion peticion) {
		Candidatura candidatura = buscar(id);
		copiar(peticion, candidatura);
		return CandidaturaRespuesta.de(candidatura);
	}

	public CandidaturaRespuesta cambiarEstado(Long id, CambioEstadoPeticion peticion) {
		Candidatura candidatura = buscar(id);
		EstadoCandidatura actual = candidatura.getEstado();
		EstadoCandidatura destino = peticion.estado();
		if (!actual.puedePasarA(destino)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"No se puede pasar de " + actual + " a " + destino + ". Permitidos: " + actual.permitidos());
		}
		candidatura.setEstado(destino);
		if (destino == EstadoCandidatura.ENVIADA && candidatura.getFechaEnvio() == null) {
			candidatura.setFechaEnvio(LocalDate.now());
		}
		return CandidaturaRespuesta.de(candidatura);
	}

	@Transactional(readOnly = true)
	public List<HistorialEstadoRespuesta> historial(Long id) {
		buscar(id);
		return historiales.findByCandidaturaIdOrderById(id).stream()
				.map(HistorialEstadoRespuesta::de)
				.toList();
	}

	private Candidatura buscar(Long id) {
		return repositorio.findByIdAndUsuarioId(id, usuarioActual.id())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidatura no encontrada"));
	}

	private void copiar(CandidaturaPeticion peticion, Candidatura candidatura) {
		candidatura.setContacto(peticion.contacto());
		candidatura.setNotas(peticion.notas());
		candidatura.setProximoPaso(peticion.proximoPaso());
		candidatura.setFechaProximoPaso(peticion.fechaProximoPaso());
		candidatura.setFechaEnvio(peticion.fechaEnvio());
	}
}
