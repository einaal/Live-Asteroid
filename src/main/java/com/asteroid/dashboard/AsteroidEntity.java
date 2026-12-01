package com.asteroid.dashboard;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "asteroids")
public class AsteroidEntity {

    @Id
    private String id;
    private String name;
    private String closeApproachDate;
    private double estimatedDiameterMaxMeters;
    private double relativeVelocityKmh;
    private double missDistanceKm;
    private boolean potentiallyHazardous;

    protected AsteroidEntity() {}

    public AsteroidEntity(String id, String name, String closeApproachDate,
                          double estimatedDiameterMaxMeters, double relativeVelocityKmh,
                          double missDistanceKm, boolean potentiallyHazardous) {
        this.id = id;
        this.name = name;
        this.closeApproachDate = closeApproachDate;
        this.estimatedDiameterMaxMeters = estimatedDiameterMaxMeters;
        this.relativeVelocityKmh = relativeVelocityKmh;
        this.missDistanceKm = missDistanceKm;
        this.potentiallyHazardous = potentiallyHazardous;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCloseApproachDate() { return closeApproachDate; }
    public double getEstimatedDiameterMaxMeters() { return estimatedDiameterMaxMeters; }
    public double getRelativeVelocityKmh() { return relativeVelocityKmh; }
    public double getMissDistanceKm() { return missDistanceKm; }
    public boolean isPotentiallyHazardous() { return potentiallyHazardous; }
}
