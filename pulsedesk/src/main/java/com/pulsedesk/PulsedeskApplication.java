package com.pulsedesk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PulsedeskApplication {

	public static void main(String[] args) {
		SpringApplication.run(PulsedeskApplication.class, args);
	}

}
