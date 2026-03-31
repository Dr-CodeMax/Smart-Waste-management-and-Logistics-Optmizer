package com.smartcity.controller;

import com.smartcity.service.BinService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final BinService binService;

    public AnalyticsController(BinService binService) {
        this.binService = binService;
    }

    @GetMapping("/bins")
    public Map<String, Object> getBinAnalytics() {
        return binService.getDashboardAnalytics();
    }
}