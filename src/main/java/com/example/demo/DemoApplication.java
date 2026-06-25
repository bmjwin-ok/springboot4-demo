package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.annotation.Id;
import org.springframework.data.jdbc.core.dialect.JdbcPostgresDialect;
import org.springframework.data.repository.ListCrudRepository;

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

record Dog(@Id int id, String name, String owner, String description) {
}

interface  DogRepository extends ListCrudRepository<Dog, Integer> {

	Collection<Dog> findByName(String name);

	Collection<Dog> findByOwner(String owner);
}
