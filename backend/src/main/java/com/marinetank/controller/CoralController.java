package com.marinetank.controller;

import com.marinetank.model.Coral;
import com.marinetank.model.Tank;
import com.marinetank.repository.CoralRepository;
import com.marinetank.repository.TankRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/corals")
public class CoralController {

    private final CoralRepository coralRepository;
    private final TankRepository tankRepository;

    public CoralController(CoralRepository coralRepository, TankRepository tankRepository) {
        this.coralRepository = coralRepository;
        this.tankRepository = tankRepository;
    }

    @GetMapping
    public List<Coral> getAll() {
        return coralRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Coral> create(@RequestBody Map<String, Object> payload) {
        Coral coral = new Coral();
        applyPayload(coral, payload);
        return ResponseEntity.ok(coralRepository.save(coral));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Coral> update(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return coralRepository.findById(id)
                .map(coral -> {
                    applyPayload(coral, payload);
                    return ResponseEntity.ok(coralRepository.save(coral));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!coralRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        coralRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void applyPayload(Coral coral, Map<String, Object> payload) {
        if (payload.containsKey("name")) coral.setName((String) payload.get("name"));
        if (payload.containsKey("species")) coral.setSpecies((String) payload.get("species"));
        if (payload.containsKey("coralType")) coral.setCoralType((String) payload.get("coralType"));
        if (payload.containsKey("lightingNeeds")) coral.setLightingNeeds((String) payload.get("lightingNeeds"));
        if (payload.containsKey("careLevel")) coral.setCareLevel((String) payload.get("careLevel"));
        if (payload.containsKey("description")) coral.setDescription((String) payload.get("description"));
        if (payload.get("tankId") != null) {
            Long tankId = Long.parseLong(payload.get("tankId").toString());
            Tank tank = tankRepository.findById(tankId).orElse(null);
            coral.setTank(tank);
        } else {
            coral.setTank(null);
        }
    }
}
