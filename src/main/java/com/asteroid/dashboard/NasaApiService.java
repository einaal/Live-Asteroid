package com.asteroid.dashboard;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class NasaApiService {

    private static final Logger log = LoggerFactory.getLogger(NasaApiService.class);

    @Value("${nasa.api.url}")
    private String apiUrl;

    @Value("${nasa.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();
    private final JsonMapper jsonMapper = new JsonMapper();
    private final AsteroidRepository asteroidRepository;

    public NasaApiService(AsteroidRepository asteroidRepository) {
        this.asteroidRepository = asteroidRepository;
    }

    public String getAsteroidFeed(String startDate, String endDate) {
        return restClient.get()
                .uri(apiUrl + "/feed?start_date={start}&end_date={end}&api_key={key}",
                        startDate, endDate, apiKey)
                .retrieve()
                .body(String.class);
    }

    public List<AsteroidDto> getParsedAsteroids(String startDate, String endDate) {
        String rawJson = getAsteroidFeed(startDate, endDate);
        JsonNode root = jsonMapper.readTree(rawJson);
        JsonNode neoByDate = root.path("near_earth_objects");

        List<AsteroidDto> result = new ArrayList<>();
        for (JsonNode dayList : neoByDate) {
            for (JsonNode neo : dayList) {
                JsonNode approach = neo.path("close_approach_data").path(0);
                result.add(new AsteroidDto(
                        neo.path("id").asString(),
                        neo.path("name").asString(),
                        approach.path("close_approach_date").asString(),
                        neo.path("estimated_diameter").path("meters").path("estimated_diameter_max").asDouble(),
                        approach.path("relative_velocity").path("kilometers_per_hour").asDouble(),
                        approach.path("miss_distance").path("kilometers").asDouble(),
                        neo.path("is_potentially_hazardous_asteroid").asBoolean()
                ));
            }
        }
        return result;
    }

    public List<AsteroidEntity> fetchAndSaveAsteroids(String startDate, String endDate) {
        List<AsteroidDto> dtos = getParsedAsteroids(startDate, endDate);

        List<AsteroidEntity> entities = dtos.stream()
                .map(dto -> new AsteroidEntity(
                        dto.id(),
                        dto.name(),
                        dto.closeApproachDate(),
                        dto.estimatedDiameterMaxMeters(),
                        dto.relativeVelocityKmh(),
                        dto.missDistanceKm(),
                        dto.potentiallyHazardous()
                ))
                .toList();

        return asteroidRepository.saveAll(entities);
    }

    @Scheduled(cron = "0 0 6 * * *")
    public void fetchDailyAsteroids() {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(6);

        log.info("Starte täglichen NASA-Sync für {} bis {}", startDate, endDate);
        try {
            var saved = fetchAndSaveAsteroids(startDate.toString(), endDate.toString());
            log.info("Täglicher NASA-Sync abgeschlossen: {} Datensätze verarbeitet.", saved.size());
        } catch (Exception ex) {
            log.error("Fehler beim täglichen NASA-Sync für {} bis {}", startDate, endDate, ex);
        }
    }
}
