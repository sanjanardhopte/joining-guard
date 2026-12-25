package com.joiningguard.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.joiningguard.entity.Placement;
import com.joiningguard.repository.PlacementRepository;

@Service
@RequiredArgsConstructor
public class PlacementService {
    private final PlacementRepository repository;
    private final CheckInService checkInService;

    @Transactional
    public Placement create(Placement placement) {
        if (!placement.getJoiningDate().isAfter(placement.getOfferDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Joining date must be after offer date");
        }
        placement.setId(null); // never overwrite an existing record
        placement.setStatus(Placement.Status.OFFER_ACCEPTED);
        Placement saved = repository.save(placement);
        checkInService.createPlan(saved);
        return saved;
    }

    public List<Placement> findAll() {
        return repository.findAll();
    }

    @Transactional
    public Placement updateStatus(Long id, Placement.Status status) {
        Placement p = find(id);
        if (p.getStatus() != Placement.Status.OFFER_ACCEPTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Placement is already closed");
        }
        p.setStatus(status);
        if (status != Placement.Status.OFFER_ACCEPTED) checkInService.cancelOpen(id);
        return p;
    }

    @Transactional
    public Placement withdrawConsent(Long id) {
        Placement p = find(id);
        p.setConsentGiven(false);
        checkInService.cancelOpen(id);
        return p;
    }

    private Placement find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Placement not found"));
    }
}
