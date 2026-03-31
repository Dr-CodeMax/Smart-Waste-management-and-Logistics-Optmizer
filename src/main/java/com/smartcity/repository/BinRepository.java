package com.smartcity.repository;

import com.smartcity.model.Bin;
import com.smartcity.model.enums.BinStatus;
import com.smartcity.model.enums.WasteCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BinRepository extends JpaRepository<Bin, Long> {

    // ==============================
    // STATUS QUERIES
    // ==============================

    long countByStatus(BinStatus status);

    List<Bin> findByStatus(BinStatus status);

    Page<Bin> findByStatus(BinStatus status, Pageable pageable);

    // ==============================
    // CATEGORY FILTER
    // ==============================

    Page<Bin> findByCategory(WasteCategory category, Pageable pageable);

    List<Bin> findByCategory(WasteCategory category);

    // ==============================
    // FILL LEVEL ANALYTICS
    // ==============================

    long countByFillLevelGreaterThanEqual(int level);

    long countByFillLevelLessThan(int level);

    // ==============================
    // BATTERY ALERTS
    // ==============================

    long countByBatteryPercentageLessThanEqual(int percentage);

    List<Bin> findByBatteryPercentageLessThanEqual(int percentage);

    // ==============================
    // ORGANIC 48-HOUR SANITATION ALERT
    // ==============================

    List<Bin> findByCategoryAndLastEmptiedTimeBeforeAndFillLevelGreaterThan(
            WasteCategory category,
            LocalDateTime time,
            int fillLevel
    );

    // ==============================
    // SEARCH
    // ==============================

    Page<Bin> findByLocationContainingIgnoreCase(String keyword, Pageable pageable);

    // ==============================
    // TELEMETRY
    // ==============================

    List<Bin> findByLastUpdatedAfter(LocalDateTime time);
}