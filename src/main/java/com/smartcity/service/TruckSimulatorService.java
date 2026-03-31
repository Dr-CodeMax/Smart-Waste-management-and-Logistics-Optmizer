package com.smartcity.service;

import com.smartcity.model.Bin;
import com.smartcity.model.enums.BinStatus;
import com.smartcity.repository.BinRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class TruckSimulatorService {

    private final BinService binService;
    private final BinRepository binRepository;
    private final OperationalLogService operationalLogService;

    private double totalFuel = 0;
    private double truckLat;
    private double truckLon;

    private static final double TRUCK_START_LAT = 17.3850;
    private static final double TRUCK_START_LON = 78.4744;

    public TruckSimulatorService(BinService binService,
                                 BinRepository binRepository,
                                 OperationalLogService operationalLogService) {
        this.binService = binService;
        this.binRepository = binRepository;
        this.operationalLogService = operationalLogService;

        this.truckLat = TRUCK_START_LAT;
        this.truckLon = TRUCK_START_LON;
    }

    @Transactional
    public void startTruckRoute(String truckId) {

        System.out.println("🚛 Truck Simulation Started");

        List<Map<String, Object>> route = binService.getOptimizedRoute();
        if (route.isEmpty()) {
            System.out.println("No bins to collect.");
            return;
        }

        for (Map<String, Object> stop : route) {
            Long binId = Long.valueOf(stop.get("id").toString());

            try {
                System.out.println("Truck travelling to Bin ID: " + binId);

                // Simulate travel
                Thread.sleep(3000);

                collectBin(binId, truckId);

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("✅ Truck finished route");
        totalFuel = 0; // reset for next route
        truckLat = TRUCK_START_LAT;
        truckLon = TRUCK_START_LON;
    }

    @Transactional
    private void collectBin(Long binId, String truckId) {

        Bin bin = binRepository.findById(binId).orElse(null);
        if (bin == null) return;

        // 1️⃣ Calculate distance
        double distanceKm = binService.calculateDistance(truckLat, truckLon, bin.getLatitude(), bin.getLongitude());

        // 2️⃣ Fuel estimation (example: 0.13 L/km)
        double fuelUsed = distanceKm * 0.13;
        totalFuel += fuelUsed;

        // 3️⃣ Log collection
        operationalLogService.logBinCollection(bin, distanceKm, fuelUsed, totalFuel, truckId);

        // 4️⃣ Reset bin after collection
        bin.setFillLevel(0);
        bin.setBatteryPercentage(100);
        bin.setStatus(BinStatus.EMPTY);
        binRepository.save(bin);

        // 5️⃣ Update truck location
        truckLat = bin.getLatitude();
        truckLon = bin.getLongitude();

        System.out.println("✔ Bin " + binId + " collected and logged");
    }
}