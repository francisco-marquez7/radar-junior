package es.radarjunior.oferta;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import es.radarjunior.TestcontainersConfiguration;
import es.radarjunior.tecnologia.TecnologiaRepository;
import jakarta.persistence.EntityManager;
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
class OfertaControllerTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	TecnologiaRepository tecnologias;

	@Autowired
	EntityManager entityManager;

	// Fuerza la escritura en la BD y vacía la caché, para que el siguiente GET lea lo realmente guardado.
	private void volcarYLimpiar() {
		entityManager.flush();
		entityManager.clear();
	}

	private long idTecnologia(String nombre) {
		return tecnologias.findByNombre(nombre).orElseThrow().getId();
	}

	// Cuerpo de una oferta válida con las tecnologías indicadas (JSON de la lista).
	private String oferta(String tecnologiasJson) {
		return """
				{"puesto": "Desarrollador Java Junior", "ubicacion": "Sevilla", "modalidad": "HIBRIDO",
				 "salarioMinAnual": 20000, "salarioMaxAnual": 24000, "tecnologias": %s}""".formatted(tecnologiasJson);
	}

	private String dosTecnologias() {
		return "[{\"tecnologiaId\": %d, \"obligatoria\": true}, {\"tecnologiaId\": %d, \"obligatoria\": false}]"
				.formatted(idTecnologia("Java"), idTecnologia("Spring Boot"));
	}

	private void esperar400(String cuerpo) throws Exception {
		mockMvc.perform(post("/api/ofertas").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
				.andExpect(status().isBadRequest());
	}

	// Crea una oferta con dos tecnologías y devuelve su id.
	private String crearOferta() throws Exception {
		String cuerpo = mockMvc.perform(post("/api/ofertas").contentType(MediaType.APPLICATION_JSON)
				.content(oferta(dosTecnologias())))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return cuerpo.replaceAll(".*\"id\":(\\d+).*", "$1");
	}

	@Test
	void crearConDosTecnologias() throws Exception {
		String cuerpo = mockMvc.perform(post("/api/ofertas").contentType(MediaType.APPLICATION_JSON)
				.content(oferta(dosTecnologias())))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.puesto").value("Desarrollador Java Junior"))
				.andExpect(jsonPath("$.modalidad").value("HIBRIDO"))
				.andExpect(jsonPath("$.tecnologias", hasSize(2)))
				.andExpect(jsonPath("$.tecnologias[0].tecnologiaId").value(idTecnologia("Java")))
				.andExpect(jsonPath("$.tecnologias[0].obligatoria").value(true))
				.andExpect(jsonPath("$.tecnologias[1].obligatoria").value(false))
				.andReturn().getResponse().getContentAsString();
		String id = cuerpo.replaceAll(".*\"id\":(\\d+).*", "$1");

		volcarYLimpiar();
		mockMvc.perform(get("/api/ofertas/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tecnologias", hasSize(2)))
				.andExpect(jsonPath("$.tecnologias[?(@.tecnologiaId == %d)].obligatoria".formatted(idTecnologia("Java"))).value(true))
				.andExpect(jsonPath("$.tecnologias[?(@.tecnologiaId == %d)].obligatoria".formatted(idTecnologia("Spring Boot"))).value(false));
	}

	@Test
	void crearSinPuesto() throws Exception {
		esperar400("{\"ubicacion\": \"Sevilla\"}");
	}

	@Test
	void crearConSalarioInvertido() throws Exception {
		esperar400("{\"puesto\": \"Dev\", \"salarioMinAnual\": 30000, \"salarioMaxAnual\": 20000}");
	}

	@Test
	void crearConEmpresaInexistente() throws Exception {
		esperar400("{\"puesto\": \"Dev\", \"empresaId\": 999999}");
	}

	@Test
	void crearConTecnologiaInexistente() throws Exception {
		esperar400("{\"puesto\": \"Dev\", \"tecnologias\": [{\"tecnologiaId\": 999999, \"obligatoria\": true}]}");
	}

	@Test
	void crearConTecnologiaRepetida() throws Exception {
		long java = idTecnologia("Java");
		esperar400("{\"puesto\": \"Dev\", \"tecnologias\": [{\"tecnologiaId\": %d, \"obligatoria\": true}, {\"tecnologiaId\": %d, \"obligatoria\": false}]}"
				.formatted(java, java));
	}

	@Test
	void obtenerInexistente() throws Exception {
		mockMvc.perform(get("/api/ofertas/999999")).andExpect(status().isNotFound());
	}

	@Test
	void listar() throws Exception {
		crearOferta();
		mockMvc.perform(get("/api/ofertas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].tecnologias", hasSize(2)));
	}

	@Test
	void actualizarCambiandoLasTecnologias() throws Exception {
		String id = crearOferta();
		String nuevas = "[{\"tecnologiaId\": %d, \"obligatoria\": true}]".formatted(idTecnologia("Python"));
		mockMvc.perform(put("/api/ofertas/" + id).contentType(MediaType.APPLICATION_JSON).content(oferta(nuevas)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tecnologias", hasSize(1)))
				.andExpect(jsonPath("$.tecnologias[0].tecnologiaId").value(idTecnologia("Python")));
		volcarYLimpiar();
		mockMvc.perform(get("/api/ofertas/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tecnologias", hasSize(1)))
				.andExpect(jsonPath("$.tecnologias[0].tecnologiaId").value(idTecnologia("Python")));
	}

	@Test
	void borrar() throws Exception {
		String id = crearOferta();
		mockMvc.perform(delete("/api/ofertas/" + id)).andExpect(status().isNoContent());
		mockMvc.perform(get("/api/ofertas/" + id)).andExpect(status().isNotFound());
	}
}
