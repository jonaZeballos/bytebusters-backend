package com.bytebusters.bytebusters_backend;

import com.bytebusters.bytebusters_backend.shared.mail.infrastructure.config.MailProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableConfigurationProperties(MailProperties.class)
public class BytebustersBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BytebustersBackendApplication.class, args);
	}

}
