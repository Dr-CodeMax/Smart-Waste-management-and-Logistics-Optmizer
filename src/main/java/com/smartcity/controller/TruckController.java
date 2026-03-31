package com.smartcity.controller;

import com.smartcity.service.TruckSimulatorService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/truck")
public class TruckController {

    private final TruckSimulatorService truckSimulatorService;

    public TruckController(TruckSimulatorService truckSimulatorService) {
        this.truckSimulatorService = truckSimulatorService;
    }

    // Run truck simulation for a given truckId
    @PostMapping("/start/{truckId}")
    public ResponseEntity<String> startTruck(@PathVariable String truckId) {
        try {
            truckSimulatorService.startTruckRoute(truckId);
            return ResponseEntity.ok("✅ Truck route executed successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("❌ Error running truck: " + e.getMessage());
        }
    }
}