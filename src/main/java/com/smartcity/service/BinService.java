package com.smartcity.service;

import com.smartcity.model.Bin;
import com.smartcity.model.BinHistory;
import com.smartcity.model.enums.BinStatus;
import com.smartcity.model.enums.WasteCategory;
import com.smartcity.repository.BinRepository;
import com.smartcity.repository.BinHistoryRepository;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BinService {

    private final BinRepository binRepository;
    private final BinHistoryRepository binHistoryRepository;

    private static final int HIGH_FILL_THRESHOLD = 80;
    private static final int LOW_BATTERY_THRESHOLD = 25;
    private static final int ORGANIC_SANITATION_HOURS = 48;

    // GHMC Garbage Truck Starting Point (Aghapura Yard)
    private static final double TRUCK_START_LAT = 17.3850;
    private static final double TRUCK_START_LON = 78.4744;

    public BinService(BinRepository binRepository,
                      BinHistoryRepository binHistoryRepository) {
        this.binRepository = binRepository;
        this.binHistoryRepository = binHistoryRepository;
    }

    // ================== COUNTS ==================

    public long getFullBinsCount() {
        return binRepository.countByStatus(BinStatus.READY_FOR_COLLECTION);
    }

    public long getPartialBinsCount() {
        return binRepository.countByStatus(BinStatus.PARTIAL);
    }

    public long getEmptyBinsCount() {
        return binRepository.countByStatus(BinStatus.EMPTY);
    }

    public long getHighFillBinsCount() {
        return binRepository.countByFillLevelGreaterThanEqual(HIGH_FILL_THRESHOLD);
    }

    public long getLowBatteryBinsCount() {
        return binRepository.countByBatteryPercentageLessThanEqual(LOW_BATTERY_THRESHOLD);
    }

    // ================== ORGANIC SANITATION ALERT ==================

    public List<Bin> getOverdueOrganicBins() {

        LocalDateTime cutoffTime =
                LocalDateTime.now().minusHours(ORGANIC_SANITATION_HOURS);

        return binRepository
                .findByCategoryAndLastEmptiedTimeBeforeAndFillLevelGreaterThan(
                        WasteCategory.ORGANIC,
                        cutoffTime,
                        0
                );
    }

    public long getOverdueOrganicBinsCount() {
        return getOverdueOrganicBins().size();
    }

    public boolean hasActiveAlerts() {
        return getFullBinsCount() > 0
                || getLowBatteryBinsCount() > 0
                || getOverdueOrganicBinsCount() > 0;
    }

    // ================== DASHBOARD ANALYTICS ==================

    public Map<String, Object> getDashboardAnalytics() {

        Map<String, Object> data = new HashMap<>();

        List<Bin> bins = binRepository.findAll();

        long full = bins.stream().filter(b -> b.getFillLevel() >= 90).count();
        long partial = bins.stream().filter(b -> b.getFillLevel() >= 40 && b.getFillLevel() < 88).count();
        long empty = bins.stream().filter(b -> b.getFillLevel() < 40).count();

        long overdueOrganic = getOverdueOrganicBinsCount();

        data.put("full", full);
        data.put("partial", partial);
        data.put("empty", empty);
        data.put("lowBattery", getLowBatteryBinsCount());
        data.put("highFill", getHighFillBinsCount());
        data.put("overdueOrganic", overdueOrganic);
        data.put("alertActive", hasActiveAlerts());
        data.put("timestamp", LocalDateTime.now());

        List<BinHistory> history =
                binHistoryRepository.findTop20ByOrderByTimestampDesc();

        List<BinHistory> sortedHistory = history.stream()
                .sorted(Comparator.comparing(BinHistory::getTimestamp))
                .collect(Collectors.toList());

        List<String> trendLabels = sortedHistory.stream()
                .map(h -> h.getTimestamp().toLocalTime().withNano(0).toString())
                .collect(Collectors.toList());

        List<Integer> trendValues = sortedHistory.stream()
                .map(BinHistory::getFillLevel)
                .collect(Collectors.toList());

        data.put("trendLabels", trendLabels);
        data.put("trendValues", trendValues);

        return data;
    }

    // ================== SAVE HISTORY ==================

    public void saveBinHistory(Bin bin) {

        BinHistory history = new BinHistory();
        history.setBinId(bin.getId());
        history.setFillLevel(bin.getFillLevel());
        history.setTimestamp(LocalDateTime.now());

        binHistoryRepository.save(history);
    }

    // ================== SMART PRIORITY CALCULATION ==================

    public int calculatePriority(Bin bin) {

        int score = 0;

        score += bin.getFillLevel();

        if (bin.getCategory() == WasteCategory.ORGANIC &&
                bin.getLastEmptiedTime() != null &&
                bin.getLastEmptiedTime().isBefore(
                        LocalDateTime.now().minusHours(ORGANIC_SANITATION_HOURS))) {

            score += 50;
        }

        if (bin.getBatteryPercentage() <= LOW_BATTERY_THRESHOLD) {
            score += 30;
        }

        return score;
    }

    // ================== PRIORITY BIN LIST ==================

    public List<Map<String, Object>> getPriorityBins() {

        List<Bin> bins = binRepository.findAll();

        return bins.stream()
                .map(bin -> {

                    Map<String, Object> data = new HashMap<>();

                    data.put("id", bin.getId());
                    data.put("location", bin.getLocation());
                    data.put("fillLevel", bin.getFillLevel());
                    data.put("battery", bin.getBatteryPercentage());
                    data.put("category", bin.getCategory());
                    data.put("priorityScore", calculatePriority(bin));

                    return data;
                })
                .sorted((a, b) ->
                        Integer.compare(
                                (int) b.get("priorityScore"),
                                (int) a.get("priorityScore")
                        ))
                .limit(5)
                .collect(Collectors.toList());
    }

    // ================== DISTANCE CALCULATION ==================

    // BinService.java
// Change from private to public
public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
    final int EARTH_RADIUS = 6371;
    double latDistance = Math.toRadians(lat2 - lat1);
    double lonDistance = Math.toRadians(lon2 - lon1);

    double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
            + Math.cos(Math.toRadians(lat1))
            * Math.cos(Math.toRadians(lat2))
            * Math.sin(lonDistance / 2)
            * Math.sin(lonDistance / 2);

    double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

    return EARTH_RADIUS * c;
}


    // ================== TRUCK ROUTE OPTIMIZATION ==================

public List<Map<String, Object>> getOptimizedRoute() {

    double currentLat = TRUCK_START_LAT;
    double currentLon = TRUCK_START_LON;

    List<Bin> bins = binRepository.findAll();
    List<Map<String, Object>> route = new ArrayList<>();

    List<Bin> remainingBins = new ArrayList<>(bins);

    while (!remainingBins.isEmpty()) {

        Bin bestBin = null;
        double bestScore = -999;

        for (Bin bin : remainingBins) {

            double distance = calculateDistance(
                    currentLat,
                    currentLon,
                    bin.getLatitude(),
                    bin.getLongitude()
            );

            int fillScore = bin.getFillLevel();

            int batteryRisk = 0;
            if (bin.getBatteryPercentage() <= 25) {
                batteryRisk = 30;
            }

            int organicRisk = 0;

            if (bin.getCategory().name().equals("ORGANIC")) {

                if (bin.getLastEmptiedTime() != null) {

                    long hours =
                            java.time.Duration.between(
                                    bin.getLastEmptiedTime(),
                                    LocalDateTime.now()
                            ).toHours();

                    if (hours > 48) {
                        organicRisk = 50;
                    }
                }
            }

            int predictionRisk = 0;
            if (bin.getFillLevel() > 70) {
                predictionRisk = 20;
            }

            double distanceFactor = 100 - distance;

            double score =
                    fillScore +
                    batteryRisk +
                    organicRisk +
                    predictionRisk +
                    distanceFactor;

            if (score > bestScore) {
                bestScore = score;
                bestBin = bin;
            }
        }

        if (bestBin == null) break;

        Map<String, Object> stop = new HashMap<>();

        stop.put("id", bestBin.getId());
        stop.put("location", bestBin.getLocation());
        stop.put("lat", bestBin.getLatitude());
        stop.put("lon", bestBin.getLongitude());
        stop.put("fillLevel", bestBin.getFillLevel());
        stop.put("battery", bestBin.getBatteryPercentage());
        stop.put("category", bestBin.getCategory());

        route.add(stop);

        currentLat = bestBin.getLatitude();
        currentLon = bestBin.getLongitude();

        remainingBins.remove(bestBin);
    }

    return route;
}
    // ================== CREATE BIN WITH GEOCODING ==================

    public Bin createBinWithGeocoding(Long id,
                                      String location,
                                      WasteCategory category) {

        try {

            RestTemplate restTemplate = new RestTemplate();

            String encodedLocation =
                    URLEncoder.encode(location, StandardCharsets.UTF_8);

            String url =
                    "https://nominatim.openstreetmap.org/search?format=json&q="
                            + encodedLocation;

            org.springframework.http.HttpHeaders headers =
                    new org.springframework.http.HttpHeaders();

            headers.set("User-Agent", "SmartCityApp");

            org.springframework.http.HttpEntity<String> entity =
                    new org.springframework.http.HttpEntity<>(headers);

            ResponseEntity<List<Map<String, Object>>> response =
                    restTemplate.exchange(
                            URI.create(url),
                            HttpMethod.GET,
                            entity,
                            new ParameterizedTypeReference<List<Map<String, Object>>>() {}
                    );

            List<Map<String, Object>> body = response.getBody();

            if (body == null || body.isEmpty()) {
                throw new RuntimeException("Location not found");
            }

            Map<String, Object> result = body.get(0);

            double lat = Double.parseDouble(result.get("lat").toString());
            double lon = Double.parseDouble(result.get("lon").toString());

            Bin bin = new Bin();
            bin.setId(id);
            bin.setLocation(location);
            bin.setCategory(category);
            bin.setLatitude(lat);
            bin.setLongitude(lon);
            bin.setFillLevel(0);
            bin.setBatteryPercentage(100);
            bin.setStatus(BinStatus.EMPTY);
            bin.setCollectionStatus("COLLECTED");
            bin.setCollectorName(null);
            bin.setLastUpdated(LocalDateTime.now());
            bin.setLastEmptiedTime(LocalDateTime.now());

            return binRepository.save(bin);

        } catch (Exception e) {
            throw new RuntimeException("Geocoding failed: " + e.getMessage());
        }
    }
}