package es.radarjunior.empresa;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import es.radarjunior.TestcontainersConfiguration;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
class EmpresaControllerTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	EntityManager entityManager;

	// Fuerza la escritura en la BD y vacía la caché, para que el siguiente GET lea lo realmente guardado.
	private void volcarYLimpiar() {
		entityManager.flush();
		entityManager.clear();
	}

	private static final String ACME = """
			{"nombre": "Acme", "web": "https://acme.es", "sector": "Software", "ciudad": "Sevilla"}""";

	// Crea una empresa y devuelve su id.
	private String crearAcme() throws Exception {
		String cuerpo = mockMvc.perform(post("/api/empresas").contentType(MediaType.APPLICATION_JSON).content(ACME))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return cuerpo.replaceAll(".*\"id\":(\\d+).*", "$1");
	}

	@Test
	void crear() throws Exception {
		mockMvc.perform(post("/api/empresas").contentType(MediaType.APPLICATION_JSON).content(ACME))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.nombre").value("Acme"));
	}

	@Test
	void crearConNombreVacio() throws Exception {
		mockMvc.perform(post("/api/empresas").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\": \"\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void crearDuplicada() throws Exception {
		crearAcme();
		mockMvc.perform(post("/api/empresas").contentType(MediaType.APPLICATION_JSON).content(ACME))
				.andExpect(status().isConflict());
	}

	@Test
	void obtenerInexistente() throws Exception {
		mockMvc.perform(get("/api/empresas/999999")).andExpect(status().isNotFound());
	}

	@Test
	void listar() throws Exception {
		crearAcme();
		mockMvc.perform(get("/api/empresas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].nombre").value("Acme"));
	}

	@Test
	void actualizar() throws Exception {
		String id = crearAcme();
		mockMvc.perform(put("/api/empresas/" + id).contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\": \"Acme 2\", \"ciudad\": \"Madrid\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Acme 2"))
				.andExpect(jsonPath("$.ciudad").value("Madrid"));
		volcarYLimpiar();
		mockMvc.perform(get("/api/empresas/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Acme 2"))
				.andExpect(jsonPath("$.ciudad").value("Madrid"))
				.andExpect(jsonPath("$.web").doesNotExist());
	}

	@Test
	void borrar() throws Exception {
		String id = crearAcme();
		mockMvc.perform(delete("/api/empresas/" + id)).andExpect(status().isNoContent());
		mockMvc.perform(get("/api/empresas/" + id)).andExpect(status().isNotFound());
	}
}
