package es.radarjunior.tecnologia;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

// Catálogo de solo lectura: lo rellena Flyway.
@Entity
public class Tecnologia {

	@Id
	private Long id;

	private String nombre;
	private String categoria;

	public Long getId() { return id; }

	public String getNombre() { return nombre; }

	public String getCategoria() { return categoria; }
}
