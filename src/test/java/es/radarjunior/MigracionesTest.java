package es.radarjunior;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("dev")
@Transactional
class MigracionesTest {

	@Autowired
	JdbcTemplate jdbc;

	long usuarioId;

	@BeforeEach
	void buscarUsuarioDemo() {
		usuarioId = jdbc.queryForObject("SELECT id FROM usuario WHERE email = 'demo@radarjunior.dev'", Long.class);
	}

	private long crearOferta() {
		return jdbc.queryForObject(
				"INSERT INTO oferta (usuario_id, puesto) VALUES (?, 'Desarrollador Java Junior') RETURNING id",
				Long.class, usuarioId);
	}

	private long crearCandidatura(long ofertaId) {
		return jdbc.queryForObject(
				"INSERT INTO candidatura (usuario_id, oferta_id) VALUES (?, ?) RETURNING id",
				Long.class, usuarioId, ofertaId);
	}

	private void cambiarEstado(long candidaturaId, String estado) {
		jdbc.update("UPDATE candidatura SET estado = ? WHERE id = ?", estado, candidaturaId);
	}

	private List<Map<String, Object>> historial(long candidaturaId) {
		return jdbc.queryForList(
				"SELECT estado_anterior, estado_nuevo FROM historial_estado WHERE candidatura_id = ? ORDER BY id",
				candidaturaId);
	}

	@Test
	void alCrearLaCandidaturaElHistorialTieneUnaFila() {
		long candidaturaId = crearCandidatura(crearOferta());

		List<Map<String, Object>> filas = historial(candidaturaId);

		assertThat(filas).hasSize(1);
		assertThat(filas.get(0).get("estado_anterior")).isNull();
		assertThat(filas.get(0).get("estado_nuevo")).isEqualTo("GUARDADA");
	}

	@Test
	void soloSeRegistranLosCambiosDeEstadoReales() {
		long candidaturaId = crearCandidatura(crearOferta());

		cambiarEstado(candidaturaId, "ENVIADA");
		cambiarEstado(candidaturaId, "ENTREVISTA");
		cambiarEstado(candidaturaId, "ENTREVISTA"); // mismo valor: no cuenta

		List<Map<String, Object>> filas = historial(candidaturaId);
		assertThat(filas).hasSize(3);
		assertThat(filas.get(1)).containsEntry("estado_anterior", "GUARDADA").containsEntry("estado_nuevo", "ENVIADA");
		assertThat(filas.get(2)).containsEntry("estado_anterior", "ENVIADA").containsEntry("estado_nuevo", "ENTREVISTA");
	}

	@Test
	void unEstadoNoValidoFallaElCheck() {
		long ofertaId = crearOferta();

		assertThatThrownBy(() -> jdbc.update(
				"INSERT INTO candidatura (usuario_id, oferta_id, estado) VALUES (?, ?, 'INVENTADO')",
				usuarioId, ofertaId))
				.isInstanceOf(DataIntegrityViolationException.class)
				.hasMessageContaining("ck_candidatura_estado");
	}

	@Test
	void unaSegundaCandidaturaParaLaMismaOfertaFallaElUnique() {
		long ofertaId = crearOferta();
		crearCandidatura(ofertaId);

		assertThatThrownBy(() -> crearCandidatura(ofertaId))
				.isInstanceOf(DataIntegrityViolationException.class)
				.hasMessageContaining("uq_candidatura_oferta");
	}

	@Test
	void borrarLaOfertaBorraCandidaturaEHistorial() {
		long ofertaId = crearOferta();
		long candidaturaId = crearCandidatura(ofertaId);
		cambiarEstado(candidaturaId, "ENVIADA");

		jdbc.update("DELETE FROM oferta WHERE id = ?", ofertaId);

		assertThat(jdbc.queryForObject("SELECT count(*) FROM candidatura WHERE id = ?", Long.class, candidaturaId))
				.isZero();
		assertThat(jdbc.queryForObject("SELECT count(*) FROM historial_estado WHERE candidatura_id = ?", Long.class,
				candidaturaId)).isZero();
	}

	@Test
	void laVistaCuentaOfertasYObligatorias() {
		long tecnologiaId = jdbc.queryForObject("SELECT id FROM tecnologia WHERE nombre = 'Java'", Long.class);
		long oferta1 = crearOferta();
		long oferta2 = crearOferta();
		jdbc.update("INSERT INTO oferta_tecnologia (oferta_id, tecnologia_id, obligatoria) VALUES (?, ?, true)",
				oferta1, tecnologiaId);
		jdbc.update("INSERT INTO oferta_tecnologia (oferta_id, tecnologia_id, obligatoria) VALUES (?, ?, false)",
				oferta2, tecnologiaId);

		Map<String, Object> fila = jdbc.queryForMap(
				"SELECT ofertas, obligatoria FROM v_tecnologias_mas_pedidas WHERE usuario_id = ? AND tecnologia_id = ?",
				usuarioId, tecnologiaId);

		assertThat(fila).containsEntry("ofertas", 2L).containsEntry("obligatoria", 1L);
	}
}
