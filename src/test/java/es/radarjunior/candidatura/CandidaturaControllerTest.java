package es.radarjunior.candidatura;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import es.radarjunior.TestcontainersConfiguration;
import es.radarjunior.oferta.Oferta;
import es.radarjunior.oferta.OfertaRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("dev")
@Transactional
class CandidaturaControllerTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	OfertaRepository ofertas;

	@Autowired
	EntityManager entityManager;

	// Fuerza la escritura en la BD y vacía la caché, para que el siguiente GET lea lo realmente guardado.
	private void volcarYLimpiar() {
		entityManager.flush();
		entityManager.clear();
	}

	private long crearOferta() {
		Oferta oferta = new Oferta();
		oferta.setUsuarioId(1L);
		oferta.setPuesto("Desarrollador Java Junior");
		long id = ofertas.save(oferta).getId();
		volcarYLimpiar();
		return id;
	}

	private String cuerpo(long ofertaId) {
		return """
				{"ofertaId": %d, "contacto": "Ana (RRHH)", "notas": "Primera nota"}""".formatted(ofertaId);
	}

	// Crea una candidatura por la API y devuelve su id.
	private long crearCandidatura() throws Exception {
		String respuesta = mockMvc.perform(post("/api/candidaturas")
				.contentType(MediaType.APPLICATION_JSON).content(cuerpo(crearOferta())))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		volcarYLimpiar();
		return ((Number) com.jayway.jsonpath.JsonPath.read(respuesta, "$.id")).longValue();
	}

	private void cambiarEstado(long id, String estado) throws Exception {
		mockMvc.perform(patch("/api/candidaturas/" + id + "/estado")
				.contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"" + estado + "\"}"))
				.andExpect(status().isOk());
		volcarYLimpiar();
	}

	@Test
	void creaCandidaturaEnEstadoGuardada() throws Exception {
		long id = crearCandidatura();

		mockMvc.perform(get("/api/candidaturas/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("GUARDADA"))
				.andExpect(jsonPath("$.contacto").value("Ana (RRHH)"));
	}

	@Test
	void ofertaInexistenteDevuelve400() throws Exception {
		mockMvc.perform(post("/api/candidaturas")
				.contentType(MediaType.APPLICATION_JSON).content(cuerpo(999999)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void segundaCandidaturaParaLaMismaOfertaDevuelve409() throws Exception {
		long ofertaId = crearOferta();
		mockMvc.perform(post("/api/candidaturas")
				.contentType(MediaType.APPLICATION_JSON).content(cuerpo(ofertaId)))
				.andExpect(status().isCreated());
		volcarYLimpiar();

		mockMvc.perform(post("/api/candidaturas")
				.contentType(MediaType.APPLICATION_JSON).content(cuerpo(ofertaId)))
				.andExpect(status().isConflict());
	}

	@Test
	void pasarAEnviadaPoneLaFechaDeEnvioDeHoy() throws Exception {
		long id = crearCandidatura();

		mockMvc.perform(patch("/api/candidaturas/" + id + "/estado")
				.contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"ENVIADA\"}"))
				.andExpect(status().isOk());
		volcarYLimpiar();

		mockMvc.perform(get("/api/candidaturas/" + id))
				.andExpect(jsonPath("$.estado").value("ENVIADA"))
				.andExpect(jsonPath("$.fechaEnvio").value(LocalDate.now().toString()));
	}

	@Test
	void transicionNoPermitidaDevuelve409() throws Exception {
		long id = crearCandidatura();

		mockMvc.perform(patch("/api/candidaturas/" + id + "/estado")
				.contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"OFERTA\"}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value(
						"No se puede pasar de GUARDADA a OFERTA. Permitidos: [ENVIADA, DESCARTADA]"));
	}

	@Test
	void desdeUnEstadoFinalNoSePuedeCambiar() throws Exception {
		long id = crearCandidatura();
		cambiarEstado(id, "DESCARTADA");

		mockMvc.perform(patch("/api/candidaturas/" + id + "/estado")
				.contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"ENVIADA\"}"))
				.andExpect(status().isConflict());
	}

	@Test
	void historialTrasDosCambiosTieneTresFilasEnOrden() throws Exception {
		long id = crearCandidatura();
		cambiarEstado(id, "ENVIADA");
		cambiarEstado(id, "ENTREVISTA");

		mockMvc.perform(get("/api/candidaturas/" + id + "/historial"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(3)))
				.andExpect(jsonPath("$[0].estadoAnterior").doesNotExist())
				.andExpect(jsonPath("$[0].estadoNuevo").value("GUARDADA"))
				.andExpect(jsonPath("$[1].estadoAnterior").value("GUARDADA"))
				.andExpect(jsonPath("$[1].estadoNuevo").value("ENVIADA"))
				.andExpect(jsonPath("$[2].estadoAnterior").value("ENVIADA"))
				.andExpect(jsonPath("$[2].estadoNuevo").value("ENTREVISTA"));
	}

	@Test
	void listaFiltrandoPorEstado() throws Exception {
		long enviada = crearCandidatura();
		cambiarEstado(enviada, "ENVIADA");
		crearCandidatura();

		mockMvc.perform(get("/api/candidaturas").param("estado", "ENVIADA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(enviada));
		mockMvc.perform(get("/api/candidaturas"))
				.andExpect(jsonPath("$", hasSize(2)));
	}

	@Test
	void actualizaLasNotas() throws Exception {
		long id = crearCandidatura();

		mockMvc.perform(put("/api/candidaturas/" + id)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"notas\": \"Nota nueva\"}"))
				.andExpect(status().isOk());
		volcarYLimpiar();

		mockMvc.perform(get("/api/candidaturas/" + id))
				.andExpect(jsonPath("$.notas").value("Nota nueva"))
				.andExpect(jsonPath("$.estado").value("GUARDADA"));
	}

	@Test
	void crearSinOfertaIdDevuelve400() throws Exception {
		mockMvc.perform(post("/api/candidaturas")
				.contentType(MediaType.APPLICATION_JSON).content("{\"notas\": \"Sin oferta\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void obtenerInexistenteDevuelve404() throws Exception {
		mockMvc.perform(get("/api/candidaturas/999999"))
				.andExpect(status().isNotFound());
	}
}
