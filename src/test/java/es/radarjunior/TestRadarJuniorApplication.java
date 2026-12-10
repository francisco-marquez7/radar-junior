package es.radarjunior;

import org.springframework.boot.SpringApplication;

public class TestRadarJuniorApplication {

	public static void main(String[] args) {
		SpringApplication.from(RadarJuniorApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
