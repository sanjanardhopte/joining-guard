package com.joiningguard.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.joiningguard.entity.Placement;
import com.joiningguard.service.PlacementService;

@RestController
@RequestMapping("/api/placements")
@RequiredArgsConstructor
public class PlacementController {
    private final PlacementService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Placement create(@Valid @RequestBody Placement placement) {
        return service.create(placement);
    }

    @GetMapping
    public List<Placement> findAll() {
        return service.findAll();
    }

    @PatchMapping("/{id}/status")
    public Placement updateStatus(@PathVariable Long id, @RequestParam Placement.Status value) {
        return service.updateStatus(id, value);
    }

    @PatchMapping("/{id}/withdraw-consent")
    public Placement withdrawConsent(@PathVariable Long id) {
        return service.withdrawConsent(id);
    }
}