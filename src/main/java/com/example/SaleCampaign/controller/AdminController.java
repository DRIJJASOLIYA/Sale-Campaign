package com.example.SaleCampaign.controller;

import com.example.SaleCampaign.service.CampaignScheduler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final CampaignScheduler campaignScheduler;

    public AdminController(CampaignScheduler campaignScheduler) {
        this.campaignScheduler = campaignScheduler;
    }

    @PostMapping("/refresh-discounts")
    public ResponseEntity<Void> refreshDiscounts() {
        campaignScheduler.refreshDiscounts();
        return ResponseEntity.noContent().build();
    }
}
