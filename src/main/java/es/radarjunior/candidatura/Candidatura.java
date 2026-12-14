package es.radarjunior.candidatura;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Candidatura {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long usuarioId;
	private Long ofertaId;

	@Enumerated(EnumType.STRING)
	private EstadoCandidatura estado = EstadoCandidatura.GUARDADA;

	private LocalDate fechaEnvio;
	private String contacto;
	private String notas;
	private String proximoPaso;
	private LocalDate fechaProximoPaso;

	public Long getId() { return id; }

	public Long getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

	public Long getOfertaId() { return ofertaId; }
	public void setOfertaId(Long ofertaId) { this.ofertaId = ofertaId; }

	public EstadoCandidatura getEstado() { return estado; }
	public void setEstado(EstadoCandidatura estado) { this.estado = estado; }

	public LocalDate getFechaEnvio() { return fechaEnvio; }
	public void setFechaEnvio(LocalDate fechaEnvio) { this.fechaEnvio = fechaEnvio; }

	public String getContacto() { return contacto; }
	public void setContacto(String contacto) { this.contacto = contacto; }

	public String getNotas() { return notas; }
	public void setNotas(String notas) { this.notas = notas; }

	public String getProximoPaso() { return proximoPaso; }
	public void setProximoPaso(String proximoPaso) { this.proximoPaso = proximoPaso; }

	public LocalDate getFechaProximoPaso() { return fechaProximoPaso; }
	public void setFechaProximoPaso(LocalDate fechaProximoPaso) { this.fechaProximoPaso = fechaProximoPaso; }
}
