
package com.example.helloworld.repository;

import com.example.helloworld.entity.Animale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

//
//
// Repository per la gestione della tabella 'animali'.
// Estendendo JpaRepository ereditiamo automaticamente i metodi CRUD standard.
//
@Repository
public interface AnimaleRepository extends JpaRepository<Animale, Long> {

    //
    //
    // --- METODI DI INSERIMENTO E MODIFICA ---
    //
    // Utilizzare il metodo ereditato:
    // <S extends Animale> S save(S entity);
    //
    // Se l'entity ha ID null -> Inserimento (INSERT)
    // Se l'entity ha ID esistente -> Modifica (UPDATE)

    //
    //
    // --- METODI DI CANCELLAZIONE ---
    //
    // Utilizzare i metodi ereditati:
    // void deleteById(Long id);      -> Cancella per ID
    // void delete(Animale entity);   -> Cancella l'oggetto specifico

    //
    //
    // --- METODI DI VISUALIZZAZIONE (LETTURA) ---
    //
    // Utilizzare i metodi ereditati:
    // List<Animale> findAll();       -> Restituisce tutti i record
    // Optional<Animale> findById(Long id); -> Cerca per ID

    //
    //
    // Esempio di metodo custom per visualizzazione filtrata (Derived Query Method)
    // Cerca animali per tipo specifico
    //
    List<Animale> findByTipo(String tipo);
}