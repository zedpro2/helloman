package com.example.helloworld.controller.animals;

import com.example.helloworld.entity.Animale;
import com.example.helloworld.service.AnimaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/animali") // Best practice: versioning nell'URL
@RequiredArgsConstructor
public class AnimaleController {

    private final AnimaleService animaleService;

    //
    //
    // GET: Restituisce la lista di tutti gli animali
    //
    @GetMapping
    public ResponseEntity<List<Animale>> getAllAnimali() {
        //
        //
        // Utilizzo di var (Java 10+) per inferenza del tipo
        //
        var animali = animaleService.findAll();
        if (animali.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(animali);
    }

    //
    //
    // GET: Restituisce un singolo animale per ID
    //
    @GetMapping("/{id}")
    public ResponseEntity<Animale> getAnimaleById(@PathVariable Long id) {
        return animaleService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    //
    //
    // POST: Crea un nuovo animale
    //
    @PostMapping
    public ResponseEntity<Animale> createAnimale(@RequestBody Animale animale) {
        var savedAnimale = animaleService.save(animale);

        //
        //
        // Costruisce l'URI della risorsa creata per l'header 'Location'
        //
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(savedAnimale.getId())
                .toUri();

        return ResponseEntity.created(location).body(savedAnimale);
    }

    //
    //
    // PUT: Aggiorna un animale esistente
    //
    @PutMapping("/{id}")
    public ResponseEntity<Animale> updateAnimale(@PathVariable Long id, @RequestBody Animale animaleInput) {
        var updatedAnimale = animaleService.update(id, animaleInput);

        if (updatedAnimale == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedAnimale);
    }

    //
    //
    // PATCH: Aggiornamento parziale (es. solo età)
    // Accetta una Map JSON chiave-valore
    //
    @PatchMapping("/{id}")
    public ResponseEntity<Animale> patchAnimale(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        var patchedAnimale = animaleService.patch(id, updates);

        if (patchedAnimale == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(patchedAnimale);
    }


    //
    //
    // DELETE: Rimuove un animale dal database
    //
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnimale(@PathVariable Long id) {
        //
        //
        // Verifica preliminare esistenza (opzionale, ma consigliata)
        //
        if (animaleService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        animaleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}