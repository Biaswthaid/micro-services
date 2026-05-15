package com.ecommerce.inventory.service;

import com.ecommerce.common.core.exception.BusinessException;
import com.ecommerce.inventory.domain.entity.Inventory;
import com.ecommerce.inventory.domain.entity.InventoryLog;
import com.ecommerce.inventory.dto.StockDeductRequest;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.repository.InventoryLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryLogRepository logRepository;

    @Transactional(rollbackFor = Exception.class)
    public Inventory getInventory(Long productId, Long skuId) {
        Inventory inventory = inventoryRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getProductId, productId)
                .eq(Inventory::getSkuId, skuId));
        log.debug("查询库存：productId={}, skuId={}, result={}", productId, skuId, inventory);
        return inventory;
    }

    public Inventory getInventory(Long productId, Long skuId) {
        Inventory inventory = inventoryRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getProductId, productId)
                .eq(Inventory::getSkuId, skuId));
        return inventory;
    }

    @Transactional
    public boolean deductStock(StockDeductRequest request) {
        // Try to lock stock using optimistic locking
        int maxAttempts = 3;

        for (int i = 0; i < maxAttempts; i++) {
            Inventory inventory = inventoryRepository.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Inventory>()
                    .eq(Inventory::getProductId, request.getProductId())
                    .eq(Inventory::getSkuId, request.getSkuId())
                    .last("FOR UPDATE"));

            if (inventory == null) {
                throw new BusinessException("库存信息不存在");
            }

            if (inventory.getQuantity() < request.getQuantity()) {
                throw new BusinessException("库存不足");
            }

            try {
                boolean updated = inventoryRepository.tryLockStock(
                    request.getProductId(),
                    request.getSkuId(),
                    request.getQuantity(),
                    inventory.getVersion());

                if (updated) {
                    // Create inventory log
                    InventoryLog log = new InventoryLog();
                    log.setInventoryId(inventory.getId());
                    log.setChangeQuantity(-request.getQuantity());
                    log.setBeforeQuantity(inventory.getQuantity());
                    log.setAfterQuantity(inventory.getQuantity() - request.getQuantity());
                    log.setOrderNo(request.getOrderNo());
                    log.setRemark("下单锁定库存");
                    logRepository.insert(log);
                    log.info("库存锁定成功：orderId={}, productId={}, skuId={}, quantity={}",
                        request.getOrderNo(), request.getProductId(), request.getSkuId(), request.getQuantity());
                    return true;
                }
            } catch (Exception e) {
                log.warn("库存锁定失败，尝试次数：{}, 错误：{}", i + 1, e.getMessage());
                if (i == maxAttempts - 1) {
                    throw new BusinessException("库存锁定失败，请重试");
                }
                // Retry with exponential backoff
                try {
                    Thread.sleep(100 * (i + 1));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new BusinessException("库存锁定被中断");
                }
            }
        }
        throw new BusinessException("库存锁定失败，请重试");
    }

    @Transactional
    public void rollbackStock(StockDeductRequest request) {
        Inventory inventory = inventoryRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getProductId, request.getProductId())
                .eq(Inventory::getSkuId, request.getSkuId()));

        if (inventory == null) {
            throw new BusinessException("库存信息不存在");
        }

        // Check if need to unlock or restore quantity
        boolean updated;
        if (inventory.getLockedQuantity() >= request.getQuantity()) {
            // If locked, unlock
            updated = inventoryRepository.unlockStock(
                request.getProductId(),
                request.getSkuId(),
                request.getQuantity(),
                inventory.getVersion());
        } else {
            // If not locked, just restore quantity
            updated = inventoryRepository.restoreStockQuantity(
                request.getProductId(),
                request.getSkuId(),
                request.getQuantity(),
                inventory.getVersion());
        }

        if (!updated) {
            throw new BusinessException("库存回滚失败");
        }

        log.info("库存回滚成功：orderId={}, productId={}, skuId={}, quantity={}",
            request.getOrderNo(), request.getProductId(), request.getSkuId(), request.getQuantity());

        // Create inventory log
        InventoryLog log = new InventoryLog();
        log.setInventoryId(inventory.getId());
        log.setChangeQuantity(request.getQuantity());
        log.setBeforeQuantity(inventory.getQuantity() - request.getQuantity());
        log.setAfterQuantity(inventory.getQuantity());
        log.setOrderNo(request.getOrderNo());
        log.setRemark("取消订单回滚库存");
        logRepository.insert(log);
    }

    public List<Inventory> getAllInventory() {
        return inventoryRepository.selectList(null);
    }
}
