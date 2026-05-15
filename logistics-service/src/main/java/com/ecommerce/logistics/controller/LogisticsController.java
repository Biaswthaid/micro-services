package com.ecommerce.logistics.controller;

import com.ecommerce.common.core.result.Result;
import com.ecommerce.logistics.domain.entity.Shipment;
import com.ecommerce.logistics.service.LogisticsService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/logistics")
@RequiredArgsConstructor
public class LogisticsController {

    private final LogisticsService logisticsService;

    @PostMapping("/shipment")
    public Result<Void> createShipment(@RequestParam Long logisticsCompanyId,
                                       @RequestParam String trackingNo,
                                       @RequestParam String orderNo) {
        logisticsService.createShipment(orderNo, logisticsCompanyId, trackingNo);
        return Result.success();
    }

    @PostMapping("/shipment/status")
    public Result<Void> updateStatus(@RequestParam String orderNo,
                                     @RequestParam Integer status) {
        logisticsService.updateShipmentStatus(orderNo, status, null);
        return Result.success();
    }

    @GetMapping("/shipment/{orderNo}")
    public Result<Shipment> getShipmentByOrderNo(@PathVariable String orderNo) {
        Shipment shipment = logisticsService.getShipmentByOrderNo(orderNo);
        if (shipment == null) {
            return Result.fail("运单不存在");
        }
        return Result.success(shipment);
    }
}
