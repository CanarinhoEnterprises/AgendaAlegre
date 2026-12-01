package br.ufes.reserva_espacos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ReservaEspacosApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReservaEspacosApplication.class, args);
	}

}
