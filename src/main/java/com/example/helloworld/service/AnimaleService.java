
package com.example.helloworld.service;

import com.example.helloworld.entity.Animale;
import java.util.List;
import java.util.Map;
import java.util.Optional;

//
//
// Interfaccia che definisce i contratti per la business logic degli animali
//
public interface AnimaleService {

    //
    //
    // Recupera la lista completa degli animali
    //
    List<Animale> findAll();

    //
    //
    // Recupera un singolo animale tramite ID
    //
    Optional<Animale> findById(Long id);

    //
    //
    // Salva un nuovo animale nel database
    //
    Animale save(Animale animale);

    //
    //
    // Aggiorna un animale esistente
    //
    Animale update(Long id, Animale animaleDetails);

    //
    //
    // Metodo per l'aggiornamento parziale (PATCH)
    //
    Animale patch(Long id, Map<String, Object> updates);

    //
    //
    // Elimina un animale tramite ID
    //
    void delete(Long id);
}