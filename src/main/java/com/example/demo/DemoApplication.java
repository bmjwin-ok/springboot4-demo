package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.annotation.Id;
import org.springframework.data.jdbc.core.dialect.JdbcPostgresDialect;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClient;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.registry.ImportHttpServices;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@EnableResilientMethods
@ImportHttpServices(CatFactsClient.class)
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

interface CatFactsClient {

  @GetExchange("https://www.catfacts.net/api")
  CatFacts facts();
}


@Component
//class CatFactsClient {
//
//  private final RestClient http;
//
//  CatFactsClient(RestClient.Builder http) {
//    this.http = http.build();
//  }
//
//  CatFacts facts() {
//    return http.get()
//        .uri("https://www.catfacts.net/api")
//        .retrieve()
//        .body(CatFacts.class);
//  }
//
//}

record CatFacts(Collection<CatFact> facts) {
}

record CatFact(String fact) {
}

@Controller
@ResponseBody
class CatsController {
  private final AtomicInteger counter = new AtomicInteger(0);

  private final CatFactsClient catFactsClient;

  CatsController(CatFactsClient catFactsClient) {
    this.catFactsClient = catFactsClient;
  }

  @ConcurrencyLimit(10)
  @GetMapping("/cats")
  @Retryable(maxRetries = 5, includes = IllegalStateException.class)
  CatFacts getCats() {
    if (this.counter.incrementAndGet() < 5) {
      IO.println("oops!");
      throw new IllegalStateException("Simulated failure for testing resilience");
    }
    IO.println("success!");
    return catFactsClient.facts();
  }
}

@Controller
@ResponseBody
class DogController {

  private final DogRepository dogRepository;

  DogController(DogRepository dogRepository) {
    this.dogRepository = dogRepository;
  }

  @GetMapping(value = "/dogs", version = "1.0")
  Collection<Dog> getDogsv10() {
    return dogRepository.findAll();
  }

  @GetMapping(value = "/dogs", version = "1.1")
  Collection<Map<String, Object>> dogsv11() {
    return dogRepository.findAll().stream()
        .map(dog -> Map.of(
            "id", (Object) dog.id(),
            "fullName", dog.name()))
        .toList();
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

interface DogRepository extends ListCrudRepository<Dog, Integer> {

  Collection<Dog> findByName(String name);

  Collection<Dog> findByOwner(String owner);
}
