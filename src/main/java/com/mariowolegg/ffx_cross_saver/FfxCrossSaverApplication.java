package com.mariowolegg.ffx_cross_saver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FfxCrossSaverApplication {

	public static void main(String[] args) {
		SpringApplication.run(FfxCrossSaverApplication.class, args);
		System.out.println("--- Arrancando aplicación SPRING BOOT ---");
	}

}
