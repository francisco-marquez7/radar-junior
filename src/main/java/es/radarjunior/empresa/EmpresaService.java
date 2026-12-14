package es.radarjunior.empresa;

import es.radarjunior.comun.UsuarioActual;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class EmpresaService {

	private final EmpresaRepository repositorio;
	private final UsuarioActual usuarioActual;

	public EmpresaService(EmpresaRepository repositorio, UsuarioActual usuarioActual) {
		this.repositorio = repositorio;
		this.usuarioActual = usuarioActual;
	}

	@Transactional(readOnly = true)
	public List<EmpresaRespuesta> listar() {
		return repositorio.findByUsuarioIdOrderByNombre(usuarioActual.id()).stream()
				.map(EmpresaRespuesta::de)
				.toList();
	}

	@Transactional(readOnly = true)
	public EmpresaRespuesta obtener(Long id) {
		return EmpresaRespuesta.de(buscar(id));
	}

	public EmpresaRespuesta crear(EmpresaPeticion peticion) {
		if (repositorio.existsByUsuarioIdAndNombre(usuarioActual.id(), peticion.nombre())) {
			throw nombreDuplicado();
		}
		Empresa empresa = new Empresa();
		empresa.setUsuarioId(usuarioActual.id());
		copiar(peticion, empresa);
		return EmpresaRespuesta.de(repositorio.save(empresa));
	}

	public EmpresaRespuesta actualizar(Long id, EmpresaPeticion peticion) {
		Empresa empresa = buscar(id);
		if (repositorio.existsByUsuarioIdAndNombreAndIdNot(usuarioActual.id(), peticion.nombre(), id)) {
			throw nombreDuplicado();
		}
		copiar(peticion, empresa);
		return EmpresaRespuesta.de(empresa);
	}

	public void borrar(Long id) {
		repositorio.delete(buscar(id));
	}

	private Empresa buscar(Long id) {
		return repositorio.findByIdAndUsuarioId(id, usuarioActual.id())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa no encontrada"));
	}

	private void copiar(EmpresaPeticion peticion, Empresa empresa) {
		empresa.setNombre(peticion.nombre());
		empresa.setWeb(peticion.web());
		empresa.setSector(peticion.sector());
		empresa.setCiudad(peticion.ciudad());
	}

	private ResponseStatusException nombreDuplicado() {
		return new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una empresa con ese nombre");
	}
}
