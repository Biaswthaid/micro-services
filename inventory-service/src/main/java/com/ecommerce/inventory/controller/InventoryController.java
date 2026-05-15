package com.ecommerce.inventory.controller;

import com.ecommerce.common.core.result.Result;
import com.ecommerce.inventory.domain.entity.Inventory;
import com.ecommerce.inventory.dto.StockDeductRequest;
import com.ecommerce.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/product/{productId}/sku/{skuId}")
    public Result<Inventory> getInventory(@PathVariable Long productId, @PathVariable Long skuId) {
        Inventory inventory = inventoryService.getInventory(productId, skuId);
        if (inventory == null) {
            return Result.fail("库存信息不存在");
        }
        return Result.success(inventory);
    }

    @PostMapping("/deduct")
    public Result<Void> deductStock(@Valid @RequestBody StockDeductRequest request) {
        inventoryService.deductStock(
            null, request.getSkuId(), request.getQuantity(), request.getOrderNo());
        return Result.success();
    }

    @PostMapping("/rollback")
    public Result<Void> rollbackStock(@Valid @RequestBody StockDeductRequest request) {
        inventoryService.rollbackStock(
            null, request.getSkuId(), request.getQuantity(), request.getOrderNo());
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<Inventory>> getAllInventory() {
        return Result.success(inventoryService.getAllInventory());
    }
}
