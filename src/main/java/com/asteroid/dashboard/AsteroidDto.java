package com.asteroid.dashboard;

public record AsteroidDto(
        String id,
        String name,
        String closeApproachDate,
        double estimatedDiameterMaxMeters,
        double relativeVelocityKmh,
        double missDistanceKm,
        boolean potentiallyHazardous
) {}
