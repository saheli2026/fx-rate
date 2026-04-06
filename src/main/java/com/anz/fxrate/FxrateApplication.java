package com.anz.fxrate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@EnableCaching
public class FxrateApplication {

	public static void main(String[] args) {
		SpringApplication.run(FxrateApplication.class, args);
	}

}
