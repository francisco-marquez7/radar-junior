package es.radarjunior.tecnologia;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import es.radarjunior.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("dev")
@Transactional
class TecnologiaControllerTest {

	@Autowired
	MockMvc mockMvc;

	@Test
	void listarDevuelveElCatalogoCompleto() throws Exception {
		mockMvc.perform(get("/api/tecnologias"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(51)))
				.andExpect(jsonPath("$[0].nombre").isString())
				.andExpect(jsonPath("$[0].categoria").isString());
	}
}
