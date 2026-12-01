package com.asteroid.dashboard;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AsteroidRepository extends JpaRepository<AsteroidEntity, String> {
}
