
package com.example.helloworld.service.impl;

import com.example.helloworld.entity.Animale;
import com.example.helloworld.repository.AnimaleRepository;
import com.example.helloworld.service.AnimaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AnimaleServiceImpl implements AnimaleService {

    private final AnimaleRepository animaleRepository;

    //
    //
    // Implementazione: Recupera tutti gli animali
    //
    @Override
    public List<Animale> findAll() {
        return animaleRepository.findAll();
    }

    //
    //
    // Implementazione: Cerca per ID
    //
    @Override
    public Optional<Animale> findById(Long id) {
        return animaleRepository.findById(id);
    }

    //
    //
    // Implementazione: Salvataggio diretto (l'ID viene generato dal DB)
    //
    @Override
    public Animale save(Animale animale) {
        return animaleRepository.save(animale);
    }

    //
    //
    // Implementazione: Aggiornamento. Verifica esistenza e sovrascrive i campi.
    //
    @Override
    public Animale update(Long id, Animale animaleDetails) {
        return animaleRepository.findById(id)
                .map(existingAnimale -> {
                    existingAnimale.setTipo(animaleDetails.getTipo());
                    existingAnimale.setEta(animaleDetails.getEta());
                    existingAnimale.setPeso(animaleDetails.getPeso());
                    return animaleRepository.save(existingAnimale);
                })
                .orElse(null); // O lancia un'eccezione custom
    }

    //
    //
    // Implementazione PATCH: Itera sui campi inviati e aggiorna dinamicamente
    //
    @Override
    public Animale patch(Long id, Map<String, Object> updates) {
        return animaleRepository.findById(id)
                .map(existingAnimale -> {
                    updates.forEach((key, value) -> {
                        //
                        //
                        // Switch expression (Java 21 style) per mappare i campi
                        //
                        switch (key) {
                            case "tipo" -> existingAnimale.setTipo((String) value);
                            case "eta" -> existingAnimale.setEta((Integer) value);
                            case "peso" -> {
                                // Jackson potrebbe deserializzare i decimali come Double,
                                // quindi usiamo Number per sicurezza e convertiamo a Float
                                if (value instanceof Number numberValue) {
                                    existingAnimale.setPeso(numberValue.floatValue());
                                }
                            }
                            // Ignoriamo campi sconosciuti o id
                        }
                    });
                    return animaleRepository.save(existingAnimale);
                })
                .orElse(null);
    }

    //
    //
    // Implementazione: Cancellazione
    //
    @Override
    public void delete(Long id) {
        animaleRepository.deleteById(id);
    }
}