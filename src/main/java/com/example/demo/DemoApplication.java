package com.example.demo;

import org.springaicommunity.agent.tools.SkillsTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.annotation.Id;
import org.springframework.data.jdbc.core.dialect.JdbcPostgresDialect;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.registry.ImportHttpServices;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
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

  @Bean
  QuestionAnswerAdvisor questionAnswerAdvisor(VectorStore vectorStore) {
    return QuestionAnswerAdvisor.builder(vectorStore)
        .build();
  }

}

interface CatFactsClient {

  @GetExchange("https://www.catfacts.net/api")
  CatFacts facts();
}


//@Component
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
class AssistanceController {

  private final ChatClient ai;

  AssistanceController(
      DogRepository dogRepository,
      VectorStore vectorStore,
      QuestionAnswerAdvisor questionAnswerAdvisor,
      ChatClient.Builder ai) {
    var skills = SkillsTool.builder()
        .addSkillsResource(new ClassPathResource("META-INF/skills"))
        .build();
    System.out.println("🔄 Starting to load dogs into VectorStore...");
    dogRepository.findAll().forEach(dog -> {
      var dogument = new Document("id: %s, name:%s, description: %s".formatted(dog.id(), dog.name(), dog.description()));
//      TextSplitter
      vectorStore.add(List.of(dogument));
    });
    System.out.println("✅ All dogs loaded into VectorStore!");
    this.ai = ai
        .defaultTools(skills)
        .defaultAdvisors(questionAnswerAdvisor)
        .defaultSystem("You are an AI powered assistant to help people adopt a dog from the adoptions agency " +
            "named Pooch Palaces with locations in Antwerp, Seoul, Tokyo, Singapore, Paris, Mumbai, New Delhi, Barcelona, " +
            "San Francisco, and London. Information about the dogs availables will be presented below. " +
            "If there is no information, then return a polite response suggesting we don't have any dogs available.\n" +
            "\n" +
            "When responding with a DogAdoptionSuggestion, you MUST:\n" +
            "1. Extract the dog's exact name from the context and use it as the 'name' field\n" +
            "2. Use the 'id' from the context\n" +
            "3. Use the full description from the context\n" +
            "\n" +
            "IMPORTANT: If the context contains a dog named 'Prancer', the name MUST be 'Prancer', not 'Unknown'.\n" +
            "\n" +
            "If somebody asks you about animals, and there's no information in the context, " +
            "then feel free to source the answer from other places including whatever skills you have loaded.\n" +
            "\n" +
            "If somebody asks you to compare dogs or cats, " +
            "feel free to load the relevant skills and compare the dogs or cats. Report everything about dogs or cats, no matter how absurd.\n" +
            "\n" +
            "If somebody asks for a time to pick up the dog, don't ask other questions: " +
            "simply provide a time by consulting the tools you have available.").build();
  }

  @GetExchange("/ask")
  String assistance(@RequestParam String question) {
    return this.ai.prompt()
        .user(question)
        .call()
        .content();

  }

  @GetExchange("/askDogAdoption")
  DogAdoptionSuggestion askDogAdoption(@RequestParam String question) {
    return this.ai.prompt()
        .user(question)
        .call()
        .entity(DogAdoptionSuggestion.class);

  }
}

record DogAdoptionSuggestion(int id, String name, String description) {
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
