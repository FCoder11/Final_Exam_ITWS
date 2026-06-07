package com.marinetank.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "tanks")
public class Tank {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private Double volumeLiters;
    private String tankType;
    private Double waterTemperature;
    private Double salinity;

    @Column(columnDefinition = "TEXT")
    private String description;

    private LocalDate setupDate;

    @OneToMany(mappedBy = "tank", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Fish> fish;

    @OneToMany(mappedBy = "tank", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Coral> corals;

    public Tank() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getVolumeLiters() { return volumeLiters; }
    public void setVolumeLiters(Double volumeLiters) { this.volumeLiters = volumeLiters; }

    public String getTankType() { return tankType; }
    public void setTankType(String tankType) { this.tankType = tankType; }

    public Double getWaterTemperature() { return waterTemperature; }
    public void setWaterTemperature(Double waterTemperature) { this.waterTemperature = waterTemperature; }

    public Double getSalinity() { return salinity; }
    public void setSalinity(Double salinity) { this.salinity = salinity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getSetupDate() { return setupDate; }
    public void setSetupDate(LocalDate setupDate) { this.setupDate = setupDate; }

    public List<Fish> getFish() { return fish; }
    public void setFish(List<Fish> fish) { this.fish = fish; }

    public List<Coral> getCorals() { return corals; }
    public void setCorals(List<Coral> corals) { this.corals = corals; }
}
