package com.marinetank.controller;

import com.marinetank.model.Fish;
import com.marinetank.model.Tank;
import com.marinetank.repository.FishRepository;
import com.marinetank.repository.TankRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fish")
public class FishController {

    private final FishRepository fishRepository;
    private final TankRepository tankRepository;

    public FishController(FishRepository fishRepository, TankRepository tankRepository) {
        this.fishRepository = fishRepository;
        this.tankRepository = tankRepository;
    }

    @GetMapping
    public List<Fish> getAll() {
        return fishRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Fish> create(@RequestBody Map<String, Object> payload) {
        Fish fish = new Fish();
        applyPayload(fish, payload);
        return ResponseEntity.ok(fishRepository.save(fish));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Fish> update(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return fishRepository.findById(id)
                .map(fish -> {
                    applyPayload(fish, payload);
                    return ResponseEntity.ok(fishRepository.save(fish));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!fishRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        fishRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void applyPayload(Fish fish, Map<String, Object> payload) {
        if (payload.containsKey("name")) fish.setName((String) payload.get("name"));
        if (payload.containsKey("species")) fish.setSpecies((String) payload.get("species"));
        if (payload.containsKey("careLevel")) fish.setCareLevel((String) payload.get("careLevel"));
        if (payload.containsKey("description")) fish.setDescription((String) payload.get("description"));
        if (payload.get("maxSizeCm") != null) {
            fish.setMaxSizeCm(Double.parseDouble(payload.get("maxSizeCm").toString()));
        } else {
            fish.setMaxSizeCm(null);
        }
        if (payload.get("tankId") != null) {
            Long tankId = Long.parseLong(payload.get("tankId").toString());
            Tank tank = tankRepository.findById(tankId).orElse(null);
            fish.setTank(tank);
        } else {
            fish.setTank(null);
        }
    }
}
