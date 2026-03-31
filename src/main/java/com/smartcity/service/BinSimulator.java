package com.smartcity.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

import com.smartcity.model.Bin;
import com.smartcity.model.enums.BinStatus;
import com.smartcity.repository.BinRepository;

@Service
public class BinSimulator {

    private final BinRepository binRepository;
    private final Random random = new Random();

    public BinSimulator(BinRepository binRepository) {
        this.binRepository = binRepository;
    }

    // runs every 30 seconds
    @Scheduled(fixedRate = 30000)
    @Transactional
    public void updateBins() {

        List<Bin> bins = binRepository.findAll();

        for (Bin bin : bins) {

            int currentFill = bin.getFillLevel();
            int battery = bin.getBatteryPercentage();

            // 🔋 Battery drain (1–2% every 30 sec = 2–3% per minute)
            int drain = random.nextInt(2) + 1;
            battery = battery - drain;

            // 🔧 Auto battery replacement when very low
            if (battery <= 2) {
                battery = 100; // simulate technician replacing battery
            }

            bin.setBatteryPercentage(battery);

            // 🗑 Garbage increase
            int increase = random.nextInt(6) + 3;

            int newFill = currentFill;

            if (currentFill < 100) {
                newFill = Math.min(100, currentFill + increase);
            }

            bin.setFillLevel(newFill);

            // Status update
            if (newFill >= 90) {
                bin.setStatus(BinStatus.READY_FOR_COLLECTION);
                bin.setCollectionStatus("PENDING");
            }
            else if (newFill >= 40) {
                bin.setStatus(BinStatus.PARTIAL);
            }
            else {
                bin.setStatus(BinStatus.EMPTY);
            }

            bin.setLastUpdated(LocalDateTime.now());

            binRepository.save(bin);
        }
    }
}