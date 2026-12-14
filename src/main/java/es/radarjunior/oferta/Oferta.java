package es.radarjunior.oferta;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Oferta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long usuarioId;
	private Long empresaId;
	private String puesto;
	private String ubicacion;

	@Enumerated(EnumType.STRING)
	private Modalidad modalidad;

	private Integer salarioMinAnual;
	private Integer salarioMaxAnual;
	private String salarioTexto;
	private Integer experienciaMinMeses;
	private String textoOriginal;
	private String url;
	private LocalDate fechaPublicacion;

	@ElementCollection
	@CollectionTable(name = "oferta_tecnologia", joinColumns = @JoinColumn(name = "oferta_id"))
	private List<TecnologiaDeOferta> tecnologias = new ArrayList<>();

	public Long getId() { return id; }

	public Long getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

	public Long getEmpresaId() { return empresaId; }
	public void setEmpresaId(Long empresaId) { this.empresaId = empresaId; }

	public String getPuesto() { return puesto; }
	public void setPuesto(String puesto) { this.puesto = puesto; }

	public String getUbicacion() { return ubicacion; }
	public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

	public Modalidad getModalidad() { return modalidad; }
	public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }

	public Integer getSalarioMinAnual() { return salarioMinAnual; }
	public void setSalarioMinAnual(Integer salarioMinAnual) { this.salarioMinAnual = salarioMinAnual; }

	public Integer getSalarioMaxAnual() { return salarioMaxAnual; }
	public void setSalarioMaxAnual(Integer salarioMaxAnual) { this.salarioMaxAnual = salarioMaxAnual; }

	public String getSalarioTexto() { return salarioTexto; }
	public void setSalarioTexto(String salarioTexto) { this.salarioTexto = salarioTexto; }

	public Integer getExperienciaMinMeses() { return experienciaMinMeses; }
	public void setExperienciaMinMeses(Integer experienciaMinMeses) { this.experienciaMinMeses = experienciaMinMeses; }

	public String getTextoOriginal() { return textoOriginal; }
	public void setTextoOriginal(String textoOriginal) { this.textoOriginal = textoOriginal; }

	public String getUrl() { return url; }
	public void setUrl(String url) { this.url = url; }

	public LocalDate getFechaPublicacion() { return fechaPublicacion; }
	public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }

	public List<TecnologiaDeOferta> getTecnologias() { return tecnologias; }
}
