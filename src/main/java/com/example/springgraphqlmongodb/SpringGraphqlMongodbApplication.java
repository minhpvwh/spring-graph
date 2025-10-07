package com.example.springgraphqlmongodb;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for GraphQL MongoDB integration
 */
@SpringBootApplication
@Slf4j
public class SpringGraphqlMongodbApplication {

    public static void main(String[] args) {
        log.info("Starting Spring GraphQL MongoDB Application...");
        SpringApplication.run(SpringGraphqlMongodbApplication.class, args);
        log.info("Application started successfully!");
        log.info("GraphQL endpoint: http://localhost:8080/graphql");
        log.info("GraphiQL interface: http://localhost:8080/graphiql");
    }
}
