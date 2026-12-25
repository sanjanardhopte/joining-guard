package com.joiningguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class JoiningguardApplication {

	public static void main(String[] args) {
		SpringApplication.run(JoiningguardApplication.class, args);
	}

}
