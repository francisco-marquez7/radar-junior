package es.radarjunior;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Radar Junior API", version = "0.2",
		description = "API para organizar la búsqueda de empleo junior: empresas, ofertas, tecnologías y candidaturas."))
public class RadarJuniorApplication {

	public static void main(String[] args) {
		SpringApplication.run(RadarJuniorApplication.class, args);
	}

}
