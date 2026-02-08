
package com.example.helloworld.repository;

import com.example.helloworld.model.Greeting;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public class HelloRepository {

    // Simula una query al database
    public Greeting findGreeting() {
        return new Greeting(
                1L,
                "Hello World - Spring Boot 4",
                "EN",
                LocalDateTime.now()
        );
    }
}