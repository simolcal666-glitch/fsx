package com.community.groupbuying.service;

import com.community.groupbuying.entity.Inventory;
import com.community.groupbuying.entity.InventoryLog;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

public interface InventoryService {
    void deductStock(Long productId, Integer quantity);
    void releaseStock(Long productId, Integer quantity);
    Inventory getInventory(Long productId);
    void addStock(Long productId, Integer quantity, String remark);
    void adjustStock(Long productId, Integer quantity, String remark);
    List<Inventory> getStockWarningProducts();
    IPage<Inventory> listBySupplier(Long supplierId, int page, int size);
    IPage<InventoryLog> getLogs(Long productId, int page, int size);
}
