package com.transporte.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.transporte.model.User;
import com.transporte.model.UserRole;
import com.transporte.repository.UserRepository;

@Configuration
public class DataInitializer {

	@Bean
	public CommandLineRunner init(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			if(userRepository.findByUsername("admin").isEmpty()) {
				User admin = new User();
				admin.setUsername("admin");
				admin.setPassword(passwordEncoder.encode("admin"));
				admin.setRole(UserRole.ADMIN);
				userRepository.save(admin);
				System.out.println("usuario creado");
			}
		};
	}
}
