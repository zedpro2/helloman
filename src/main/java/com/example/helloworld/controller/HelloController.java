package com.example.helloworld.controller;

import com.example.helloworld.dto.GreetingResponseDTO;
import com.example.helloworld.service.HelloService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hello")
@RequiredArgsConstructor
public class HelloController {

    private final HelloService helloService;

    @GetMapping
    public ResponseEntity<GreetingResponseDTO> sayHello() {
        GreetingResponseDTO response = helloService.getHelloMessage();
        return ResponseEntity.ok(response);
    }
}