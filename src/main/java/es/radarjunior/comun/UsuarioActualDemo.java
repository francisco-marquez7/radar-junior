package es.radarjunior.comun;

import org.springframework.stereotype.Component;

// Usuario demo que crea db/dev/R__usuario_demo.sql (id 1).
// Se sustituye por el usuario autenticado en la fase 3.
@Component
public class UsuarioActualDemo implements UsuarioActual {

	@Override
	public Long id() {
		return 1L;
	}
}
