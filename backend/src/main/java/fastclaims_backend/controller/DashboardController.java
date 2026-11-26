package fastclaims_backend.controller;

import fastclaims_backend.dto.DashboardResponse;
import fastclaims_backend.service.DashboardService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse getDashboard() {

        return dashboardService.getDashboard();
    }
}