package com.example.helloworld.service.impl;

import com.example.helloworld.dto.GreetingResponseDTO;
import com.example.helloworld.mapper.GreetingMapper;
import com.example.helloworld.model.Greeting;
import com.example.helloworld.repository.HelloRepository;
import com.example.helloworld.service.HelloService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor // Iniezione dipendenze via costruttore (Lombok)
public class HelloServiceImpl implements HelloService {

    private final HelloRepository helloRepository;
    private final GreetingMapper greetingMapper;

    @Override
    public GreetingResponseDTO getHelloMessage() {
        // 1. Recupera dati grezzi
        Greeting greetingModel = helloRepository.findGreeting();

        // 2. Eventuale logica di business extra qui...

        // 3. Mappa e ritorna
        return greetingMapper.toDto(greetingModel);
    }
}