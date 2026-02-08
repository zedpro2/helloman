
package com.example.helloworld.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Greeting {
    private Long id;
    private String message;
    private String language;
    private LocalDateTime createdAt;
}