package es.radarjunior.candidatura;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import java.time.OffsetDateTime;
import org.hibernate.annotations.Immutable;

// Solo lectura: las filas las escribe el trigger de la base de datos, nunca Java.
@Entity
@Immutable
public class HistorialEstado {

	@Id
	private Long id;

	private Long candidaturaId;

	@Enumerated(EnumType.STRING)
	private EstadoCandidatura estadoAnterior;

	@Enumerated(EnumType.STRING)
	private EstadoCandidatura estadoNuevo;

	private OffsetDateTime fecha;

	public Long getId() { return id; }
	public Long getCandidaturaId() { return candidaturaId; }
	public EstadoCandidatura getEstadoAnterior() { return estadoAnterior; }
	public EstadoCandidatura getEstadoNuevo() { return estadoNuevo; }
	public OffsetDateTime getFecha() { return fecha; }
}
