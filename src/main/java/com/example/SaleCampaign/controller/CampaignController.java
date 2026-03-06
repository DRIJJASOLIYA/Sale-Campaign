package com.example.SaleCampaign.controller;

import com.example.SaleCampaign.dto.CampaignResponseDTO;
import com.example.SaleCampaign.dto.CampaignRequestDTO;
import com.example.SaleCampaign.service.CampaignService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @PostMapping
    public ResponseEntity<CampaignResponseDTO> createCampaign(@Valid @RequestBody CampaignRequestDTO campaignRequestDTO) {
        return ResponseEntity.ok(campaignService.createCampaign(campaignRequestDTO));
    }

}
