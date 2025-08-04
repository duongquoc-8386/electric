package com.devteria.electric.controller;

import com.devteria.electric.entity.TierConfig;
import com.devteria.electric.repository.TierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tier")
@PreAuthorize("hasRole('TECHNICIAN')")

public class    TierController {

    @Autowired
    private TierRepository tierRepo;

    @PostMapping
    public ResponseEntity<TierConfig> saveTier(@RequestBody TierConfig tier) {
        return ResponseEntity.ok(tierRepo.save(tier));
    }

    @GetMapping
    public ResponseEntity<List<TierConfig>> getAllTiers() {
        return ResponseEntity.ok(tierRepo.findAll());
    }
}
