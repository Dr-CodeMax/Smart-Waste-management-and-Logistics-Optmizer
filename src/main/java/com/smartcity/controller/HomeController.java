package com.smartcity.controller;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.smartcity.repository.UserRepository;
import com.smartcity.model.Bin;
import com.smartcity.repository.BinRepository;
import com.smartcity.service.BinService;

@Controller
public class HomeController {

    private final UserRepository userRepository;
    private final BinRepository binRepository;
    private final BinService binService;

    public HomeController(UserRepository userRepository,
                          BinRepository binRepository,
                          BinService binService) {
        this.userRepository = userRepository;
        this.binRepository = binRepository;
        this.binService = binService;
    }

    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByEnabled(true);
        long disabledUsers = userRepository.countByEnabled(false);

        Map<String, Object> analytics = binService.getDashboardAnalytics();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("disabledUsers", disabledUsers);

        model.addAttribute("totalBins",
                (long) analytics.get("full")
              + (long) analytics.get("partial")
              + (long) analytics.get("empty"));

        model.addAttribute("fullBins", analytics.get("full"));
        model.addAttribute("emptyBins", analytics.get("empty"));
        model.addAttribute("lowBattery", analytics.get("lowBattery"));
        model.addAttribute("alertActive", analytics.get("alertActive"));

        model.addAttribute("activePage", "dashboard");

        return "dashboard";
    }

    @GetMapping("/bins")
    public String bins(Model model) {

        List<Bin> bins = binRepository.findAll();

        model.addAttribute("bins", bins);
        model.addAttribute("totalBins", bins.size());
        model.addAttribute("activePage", "bins");

        return "bins";
    }
}