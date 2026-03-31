package com.smartcity.repository;

import com.smartcity.model.BinHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BinHistoryRepository extends JpaRepository<BinHistory, Long> {

    // Get last 10 entries for trend chart
    List<BinHistory> findTop10ByOrderByTimestampDesc();

    // Get last 20 entries for trend chart
    List<BinHistory> findTop20ByOrderByTimestampDesc();
}