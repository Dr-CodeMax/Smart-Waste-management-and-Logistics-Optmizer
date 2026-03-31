package com.smartcity.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import com.smartcity.model.Bin;
import com.smartcity.model.enums.BinStatus;
import com.smartcity.repository.BinRepository;

@Service
public class BinCollectorService {

    private final BinRepository binRepository;

    public BinCollectorService(BinRepository binRepository) {
        this.binRepository = binRepository;
    }

    // Auto collect full bins every 20 seconds
    @Scheduled(fixedRate = 300000)
    @Transactional
    public void autoCollectBins() {

        List<Bin> bins = binRepository.findAll();

        for (Bin bin : bins) {

            if (bin.getStatus() == BinStatus.READY_FOR_COLLECTION && bin.getFillLevel()>=90) {

                System.out.println("Auto collecting bin: " + bin.getId());

                bin.setFillLevel(0);
                bin.setStatus(BinStatus.EMPTY);
                bin.setCollectionStatus("COMPLETED");
                bin.setCollectorName(null);
                bin.setLastUpdated(LocalDateTime.now());

                binRepository.save(bin);
            }
        }
    }
}