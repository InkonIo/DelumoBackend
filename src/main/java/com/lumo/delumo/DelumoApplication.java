package com.lumo.delumo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableScheduling
public class DelumoApplication {

	public static void main(String[] args) {
		loadEnvFile();
		SpringApplication.run(DelumoApplication.class, args);
	}

	private static void loadEnvFile() {
		Path envPath = Path.of(".env");
		if (!Files.exists(envPath)) {
			return;
		}
		try {
			for (String line : Files.readAllLines(envPath)) {
				line = line.trim();
				if (line.isEmpty() || line.startsWith("#")) continue;

				int idx = line.indexOf('=');
				if (idx == -1) continue;

				String key = line.substring(0, idx).trim();
				String value = line.substring(idx + 1).trim();

				if (System.getenv(key) == null && System.getProperty(key) == null) {
					System.setProperty(key, value);
				}
			}
		} catch (IOException e) {
			throw new RuntimeException("Не удалось прочитать .env файл", e);
		}
	}
}