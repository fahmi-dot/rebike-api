package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.service.AdminSettingService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping(Endpoint.ADMIN + "/settings")
@RequiredArgsConstructor
public class AdminSettingController {

    private final AdminSettingService adminSettingService;

    @GetMapping("/fee")
    public ResponseEntity<?> getFee() {
        BigDecimal fee = adminSettingService.getPlatformFeePercentage();
        return ResponseUtil.response(HttpStatus.OK, "Fee fetched successfully", Map.of("percentage", fee.multiply(new BigDecimal("100"))));
    }

    @PostMapping("/fee")
    public ResponseEntity<?> updateFee(@RequestBody Map<String, String> payload) {
        BigDecimal newFee = new BigDecimal(payload.get("percentage"));
        adminSettingService.updatePlatformFeePercentage(newFee);
        return ResponseUtil.response(HttpStatus.OK, "Fee updated successfully", null);
    }
}