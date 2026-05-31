package com.community.groupbuying.controller;

import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.Inventory;
import com.community.groupbuying.entity.InventoryLog;
import com.community.groupbuying.service.InventoryService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/{productId}")
    public Result<Inventory> getInventory(@PathVariable Long productId) {
        return Result.success(inventoryService.getInventory(productId));
    }

    @PostMapping("/{productId}/add")
    public Result<Void> addStock(
            @PathVariable Long productId,
            @RequestBody Map<String, Object> params) {
        Integer quantity = (Integer) params.get("quantity");
        String remark = (String) params.get("remark");
        inventoryService.addStock(productId, quantity, remark);
        return Result.success("入库成功", null);
    }

    @PutMapping("/{productId}/adjust")
    public Result<Void> adjustStock(
            @PathVariable Long productId,
            @RequestBody Map<String, Object> params) {
        Integer quantity = (Integer) params.get("quantity");
        String remark = (String) params.get("remark");
        inventoryService.adjustStock(productId, quantity, remark);
        return Result.success("调整成功", null);
    }

    @GetMapping("/warning")
    public Result<List<Inventory>> getStockWarning() {
        return Result.success(inventoryService.getStockWarningProducts());
    }

    // 保留原有接口（向后兼容）
    @GetMapping
    public Result<IPage<Inventory>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long supplierId) {
        return Result.success(inventoryService.listBySupplier(supplierId, page, size));
    }

    @GetMapping("/{productId}/logs")
    public Result<IPage<InventoryLog>> getLogs(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(inventoryService.getLogs(productId, page, size));
    }
}
