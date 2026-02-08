package com.example.helloworld.controller;

import com.example.helloworld.entity.Auto;
import com.example.helloworld.exception.ResourceNotFoundException;
import com.example.helloworld.service.AutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auto")
@RequiredArgsConstructor
public class AutoController {

    private final AutoService autoService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ROLE_USER', 'ROLE_ADMIN')")
    public ResponseEntity<List<Auto>> getAllAuto() {
        var autoList = autoService.findAll();
        if (autoList.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(autoList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Auto> getAutoById(@PathVariable Long id) {
        Auto auto = autoService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auto non trovata con id: " + id));
        return ResponseEntity.ok(auto);
    }

    @PostMapping
    public ResponseEntity<Auto> createAuto(@RequestBody Auto auto) {
        var savedAuto = autoService.save(auto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(savedAuto.getId())
                .toUri();

        return ResponseEntity.created(location).body(savedAuto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Auto> updateAuto(@PathVariable Long id, @RequestBody Auto autoInput) {
        var updatedAuto = autoService.update(id, autoInput);

        if (updatedAuto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedAuto);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Auto> patchAuto(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        var patchedAuto = autoService.patch(id, updates);

        if (patchedAuto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(patchedAuto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuto(@PathVariable Long id) {
        if (autoService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        autoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}