package com.marinetank.controller;

import com.marinetank.model.Tank;
import com.marinetank.repository.TankRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tanks")
public class TankController {

    private final TankRepository tankRepository;

    public TankController(TankRepository tankRepository) {
        this.tankRepository = tankRepository;
    }

    @GetMapping
    public List<Tank> getAll() {
        return tankRepository.findAll();
    }

    @PostMapping
    public Tank create(@RequestBody Tank tank) {
        tank.setId(null);
        return tankRepository.save(tank);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tank> update(@PathVariable Long id, @RequestBody Tank tankData) {
        return tankRepository.findById(id)
                .map(existing -> {
                    existing.setName(tankData.getName());
                    existing.setVolumeLiters(tankData.getVolumeLiters());
                    existing.setTankType(tankData.getTankType());
                    existing.setWaterTemperature(tankData.getWaterTemperature());
                    existing.setSalinity(tankData.getSalinity());
                    existing.setDescription(tankData.getDescription());
                    existing.setSetupDate(tankData.getSetupDate());
                    return ResponseEntity.ok(tankRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!tankRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        tankRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
