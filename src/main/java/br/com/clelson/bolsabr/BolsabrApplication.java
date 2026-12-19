package br.com.clelson.bolsabr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BolsabrApplication {

	public static void main(String[] args) {
		SpringApplication.run(BolsabrApplication.class, args);
	}
}

