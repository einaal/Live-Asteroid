package com.asteroid.dashboard;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class NasaApiController {

    private final NasaApiService nasaApiService;
    private final AsteroidRepository asteroidRepository;

    public NasaApiController(NasaApiService nasaApiService, AsteroidRepository asteroidRepository) {
        this.nasaApiService = nasaApiService;
        this.asteroidRepository = asteroidRepository;
    }

    @GetMapping("/api/asteroids/raw")
    public String getRawAsteroids(
            @RequestParam(defaultValue = "2026-11-20") String startDate,
            @RequestParam(defaultValue = "2026-11-27") String endDate) {
        return nasaApiService.getAsteroidFeed(startDate, endDate);
    }

    @GetMapping("/api/asteroids")
    public List<AsteroidDto> getAsteroids(
            @RequestParam(defaultValue = "2026-11-20") String startDate,
            @RequestParam(defaultValue = "2026-11-27") String endDate) {
        return nasaApiService.getParsedAsteroids(startDate, endDate);
    }

    @GetMapping("/api/asteroids/sync")
    public List<AsteroidEntity> syncAsteroids(
            @RequestParam(defaultValue = "2026-11-20") String startDate,
            @RequestParam(defaultValue = "2026-11-27") String endDate) {
        return nasaApiService.fetchAndSaveAsteroids(startDate, endDate);
    }

    @GetMapping("/api/asteroids/saved")
    public List<AsteroidEntity> getSavedAsteroids() {
        return asteroidRepository.findAll();
    }
}
