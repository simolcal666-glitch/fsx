package com.community.groupbuying.task;

import com.community.groupbuying.service.impl.InventoryServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockWarningScheduler {

    private final InventoryServiceImpl inventoryService;

    /**
     * 每30分钟扫描一次低库存商品，发送预警通知
     */
    @Scheduled(fixedRate = 1800000) // 30分钟
    public void scanLowStock() {
        log.info("开始扫描低库存商品...");
        try {
            inventoryService.scanAndNotifyLowStock();
            log.info("低库存扫描完成");
        } catch (Exception e) {
            log.error("低库存扫描失败", e);
        }
    }
}
