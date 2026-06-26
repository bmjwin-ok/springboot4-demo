package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.annotation.Id;
import org.springframework.data.jdbc.core.dialect.JdbcPostgresDialect;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Collection;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	@Bean
  JdbcPostgresDialect jdbcPostgresDialect() {
		return JdbcPostgresDialect.INSTANCE;
	}

}

@Controller
@ResponseBody
class DogController {

	private final DogRepository dogRepository;

	DogController(DogRepository dogRepository) {
		this.dogRepository = dogRepository;
	}

	@GetMapping("/dogs")
	Collection<Dog> getDogs() {
		return dogRepository.findAll();
	}

	Collection<Dog> getDogsByName(String name) {
		return dogRepository.findByName(name);
	}

	Collection<Dog> getDogsByOwner(String owner) {
		return dogRepository.findByOwner(owner);
	}
}

record Dog(@Id int id, String name, String owner, String description) {
}

interface  DogRepository extends ListCrudRepository<Dog, Integer> {

	Collection<Dog> findByName(String name);

	Collection<Dog> findByOwner(String owner);
}
