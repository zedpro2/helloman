package com.example.helloworld.service;

import com.example.helloworld.entity.Auto;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface AutoService {

    List<Auto> findAll();

    Optional<Auto> findById(Long id);

    Auto save(Auto auto);

    Auto update(Long id, Auto autoDetails);

    Auto patch(Long id, Map<String, Object> updates);

    void delete(Long id);
}