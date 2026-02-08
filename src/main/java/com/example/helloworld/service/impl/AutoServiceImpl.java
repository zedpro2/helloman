package com.example.helloworld.service.impl;

import com.example.helloworld.entity.Auto;
import com.example.helloworld.exception.AutoDamagedException;
import com.example.helloworld.exception.ResourceNotFoundException;
import com.example.helloworld.repository.AutoRepository;
import com.example.helloworld.service.AutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AutoServiceImpl implements AutoService {

    private final AutoRepository autoRepository;

    @Override
    public List<Auto> findAll() {

        throw new AutoDamagedException("Auto danneggiate");

//        return autoRepository.findAll();
    }

    @Override
    public Optional<Auto> findById(Long id) {
        return autoRepository.findById(id);
    }

    @Override
    public Auto save(Auto auto) {
        return autoRepository.save(auto);
    }

    @Override
    public Auto update(Long id, Auto autoDetails) {
        return autoRepository.findById(id)
                .map(existingAuto -> {
                    existingAuto.setMarca(autoDetails.getMarca());
                    existingAuto.setModello(autoDetails.getModello());
                    existingAuto.setKilometri(autoDetails.getKilometri());
                    return autoRepository.save(existingAuto);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Auto non trovata con id: " + id));
    }

    @Override
    public Auto patch(Long id, Map<String, Object> updates) {
        return autoRepository.findById(id)
                .map(existingAuto -> {
                    updates.forEach((key, value) -> {
                        switch (key) {
                            case "marca" -> existingAuto.setMarca((String) value);
                            case "modello" -> existingAuto.setModello((String) value);
                            case "kilometri" -> existingAuto.setKilometri((Integer) value);
                        }
                    });
                    return autoRepository.save(existingAuto);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Auto non trovata con id: " + id));
    }

    @Override
    public void delete(Long id) {
        if (!autoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Impossibile cancellare. Auto non trovata con id: " + id);
        }
        autoRepository.deleteById(id);
    }
}