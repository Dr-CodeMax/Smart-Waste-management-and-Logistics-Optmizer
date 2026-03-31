package com.smartcity.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.*;
import java.time.LocalDateTime;

import com.smartcity.model.Bin;
import com.smartcity.model.enums.BinStatus;
import com.smartcity.model.enums.WasteCategory;
import com.smartcity.repository.BinRepository;
import com.smartcity.service.BinService;

@RestController
@RequestMapping("/api/bins")
public class BinRestController {

    private final BinRepository binRepository;
    private final BinService binService;

    public BinRestController(BinRepository binRepository,
                             BinService binService) {
        this.binRepository = binRepository;
        this.binService = binService;
    }

    // ================= GET ALL =================

    @GetMapping
    public List<Bin> getAllBins() {
        return binRepository.findAll();
    }

    // ================= GET BY ID =================

    @GetMapping("/{id}")
    public ResponseEntity<Bin> getBinById(@PathVariable Long id) {
        return binRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ================= PRIORITY =================

    @GetMapping("/priority")
    public List<Map<String, Object>> getPriorityBins() {
        return binService.getPriorityBins();
    }

    // ================= CREATE =================

    @PostMapping
    public ResponseEntity<?> createBin(@RequestBody Map<String, String> request) {

        try {

            Long id = Long.parseLong(request.get("id"));
            String location = request.get("location");
            String categoryInput = request.get("category");

            WasteCategory category =
                    WasteCategory.valueOf(categoryInput.toUpperCase());

            Bin savedBin =
                    binService.createBinWithGeocoding(id, location, category);

            return ResponseEntity.ok(savedBin);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Error: " + e.getMessage());
        }
    }

    // ================= UPDATE =================

    @PutMapping("/{id}")
    public ResponseEntity<Bin> updateBin(@PathVariable Long id,
                                         @RequestBody Bin updatedBin) {

        return binRepository.findById(id)
                .map(bin -> {

                    bin.setLocation(updatedBin.getLocation());
                    bin.setCategory(updatedBin.getCategory());
                    bin.setStatus(updatedBin.getStatus());
                    bin.setFillLevel(updatedBin.getFillLevel());
                    bin.setCollectionStatus(updatedBin.getCollectionStatus());
                    bin.setCollectorName(updatedBin.getCollectorName());
                    bin.setBatteryPercentage(updatedBin.getBatteryPercentage());
                    bin.setLatitude(updatedBin.getLatitude());
                    bin.setLongitude(updatedBin.getLongitude());
                    bin.setLastUpdated(LocalDateTime.now());

                    return ResponseEntity.ok(binRepository.save(bin));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ================= ROUTE =================

    @GetMapping("/route/optimized")
    public List<Map<String, Object>> getOptimizedRoute() {
        return binService.getOptimizedRoute();
    }

    // ================= COLLECT BIN =================

    @PutMapping("/collect/{id}")
public ResponseEntity<?> collectBin(@PathVariable Long id) {

    Optional<Bin> optionalBin = binRepository.findById(id);

    if (optionalBin.isEmpty()) {
        return ResponseEntity.notFound().build();
    }

    Bin bin = optionalBin.get();

    // 🗑 Garbage collected
    bin.setFillLevel(0);
    bin.setStatus(BinStatus.EMPTY);

    // 🔋 Battery replaced by truck
    if (bin.getBatteryPercentage() <= 25) {
        bin.setBatteryPercentage(100);
    }

    bin.setCollectionStatus("COMPLETED");
    bin.setCollectorName("SMART_TRUCK");

    bin.setLastEmptiedTime(LocalDateTime.now());
    bin.setCollectionTime(LocalDateTime.now());
    bin.setLastUpdated(LocalDateTime.now());

    binRepository.save(bin);

    return ResponseEntity.ok("Bin Collected & Battery Replaced");
}

@GetMapping("/route/coordinates")
public List<Map<String, Double>> getRouteCoordinates() {

    List<Map<String, Object>> route = binService.getOptimizedRoute();

    List<Map<String, Double>> coordinates = new ArrayList<>();

    for (Map<String, Object> bin : route) {

        Map<String, Double> point = new HashMap<>();

        point.put("lat", (Double) bin.get("latitude"));
        point.put("lng", (Double) bin.get("longitude"));

        coordinates.add(point);
    }

    return coordinates;
}


    // ================= DELETE =================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBin(@PathVariable Long id) {

        if (!binRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        binRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}