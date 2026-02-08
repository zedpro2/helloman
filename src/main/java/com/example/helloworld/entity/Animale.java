package com.example.helloworld.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//
//
// Entity che rappresenta la tabella 'animali' sul database PostgreSQL
//
@Entity
@Table(name = "animali")
@Data // Genera Getter, Setter, toString, ecc. (Lombok)
@NoArgsConstructor // Costruttore vuoto richiesto da JPA
@AllArgsConstructor // Costruttore con tutti i campi
public class Animale {

    //
    //
    // Chiave primaria auto-incrementante
    //
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //
    //
    // Colonna per il tipo di animale (String)
    //
    @Column(nullable = false)
    private String tipo;

    //
    //
    // Colonna per l'età (int). Uso Integer per gestire eventuali null se necessario,
    // ma la primitiva int va bene se il campo è obbligatorio.
    //
    @Column(name = "eta") // Mappo "età" su "eta" per evitare caratteri speciali nel DB
    private int eta;

    //
    //
    // Colonna per il peso (float). In Java/JPA è preferibile Float wrapper o Double.
    //
    @Column
    private Float peso;
}