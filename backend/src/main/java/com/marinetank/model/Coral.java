package com.marinetank.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "corals")
public class Coral {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String species;
    private String coralType;
    private String lightingNeeds;
    private String careLevel;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tank_id")
    @JsonIgnore
    private Tank tank;

    public Coral() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecies() { return species; }
    public void setSpecies(String species) { this.species = species; }

    public String getCoralType() { return coralType; }
    public void setCoralType(String coralType) { this.coralType = coralType; }

    public String getLightingNeeds() { return lightingNeeds; }
    public void setLightingNeeds(String lightingNeeds) { this.lightingNeeds = lightingNeeds; }

    public String getCareLevel() { return careLevel; }
    public void setCareLevel(String careLevel) { this.careLevel = careLevel; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Tank getTank() { return tank; }
    public void setTank(Tank tank) { this.tank = tank; }

    public Long getTankId() {
        return tank != null ? tank.getId() : null;
    }

    public String getTankName() {
        return tank != null ? tank.getName() : null;
    }
}
