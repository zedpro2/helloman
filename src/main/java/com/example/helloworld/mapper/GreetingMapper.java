package com.example.helloworld.mapper;

import com.example.helloworld.dto.GreetingResponseDTO;
import com.example.helloworld.model.Greeting;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class GreetingMapper {

    public GreetingResponseDTO toDto(Greeting model) {
        if (model == null) {
            return null;
        }

        // Esempio di logica di trasformazione
        String formattedDate = model.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        return new GreetingResponseDTO(
                model.getMessage(),
                formattedDate
        );
    }
}