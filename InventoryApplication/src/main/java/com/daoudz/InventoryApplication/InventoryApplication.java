package com.daoudz.InventoryApplication;

import com.daoudz.InventoryApplication.entity.productAndInventory.Category;
import com.daoudz.InventoryApplication.entity.user.Role;
import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.repository.saleRepo.CategoryRepository;
import com.daoudz.InventoryApplication.repository.userRepository.RoleRepository;
import com.daoudz.InventoryApplication.repository.userRepository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@SpringBootApplication
public class InventoryApplication {

	private final UserRepository userRepository;

	public InventoryApplication(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public static void main(String[] args) {
		SpringApplication.run(InventoryApplication.class, args);
	}

	@Bean
	public CommandLineRunner init(UserRepository repository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, CategoryRepository categoryRepository) {
		return args -> {
			Role adminRole = roleRepository.findByName("ADMIN");
			Role staffRole = roleRepository.findByName("STAFF");

			if (staffRole == null) {
				staffRole = new Role();
				staffRole.setName("STAFF");
				roleRepository.save(staffRole);
			}

			if (adminRole == null) {
				adminRole = new Role();
				adminRole.setName("ADMIN");
				roleRepository.save(adminRole);
			}

			List<User> users = userRepository.findByRoles(Set.of(adminRole));

			if (users.isEmpty()) {
				User admin = new User();
				admin.setName("admin");
				admin.setEmail("admin@example.com");
				admin.setPassword(passwordEncoder.encode("admin"));
				admin.setEnabled(true);
				admin.setRoles(Set.of(adminRole));

				userRepository.save(admin);
			}
			Optional<Category> category = categoryRepository.findByName("Electronics");
			if (!category.isPresent()) {
				Category electronics = new Category();
				electronics.setName("Electronics");
				electronics.setDescription("Electronics category");
				categoryRepository.save(electronics);
			}

		};
	}
}
