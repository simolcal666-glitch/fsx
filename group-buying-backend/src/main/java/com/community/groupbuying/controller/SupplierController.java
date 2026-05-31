package com.community.groupbuying.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.Inventory;
import com.community.groupbuying.entity.Order;
import com.community.groupbuying.entity.OrderItem;
import com.community.groupbuying.entity.Product;
import com.community.groupbuying.mapper.InventoryMapper;
import com.community.groupbuying.mapper.OrderItemMapper;
import com.community.groupbuying.mapper.OrderMapper;
import com.community.groupbuying.mapper.ProductMapper;
import com.community.groupbuying.service.InventoryService;
import com.community.groupbuying.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/supplier")
@RequiredArgsConstructor
public class SupplierController {

    private final ProductMapper productMapper;
    private final ProductService productService;
    private final InventoryMapper inventoryMapper;
    private final InventoryService inventoryService;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    @GetMapping("/products")
    public Result<?> getProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        IPage<Product> result = productService.pageList(page, size, null, null);
        return Result.success(result);
    }

    @PostMapping("/products")
    public Result<Product> createProduct(@RequestBody Product product, Authentication authentication) {
        product.setStatus(1);
        product.setSales(0);
        productMapper.insert(product);
        // 自动创建库存记录
        Inventory inv = new Inventory();
        inv.setProductId(product.getId());
        inv.setStock(product.getStock() != null ? product.getStock() : 0);
        inv.setLockedStock(0);
        inv.setWarningStock(10);
        inv.setUpdateTime(java.time.LocalDateTime.now());
        inventoryMapper.insert(inv);
        return Result.success("创建成功", product);
    }

    @PutMapping("/products/{id}")
    public Result<Product> updateProduct(@PathVariable Long id, @RequestBody Product product, Authentication authentication) {
        Product existing = productMapper.selectById(id);
        if (existing == null) {
            return Result.error("商品不存在");
        }
        product.setId(id);
        productMapper.updateById(product);
        Product updated = productMapper.selectById(id);
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/products/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id, Authentication authentication) {
        productMapper.deleteById(id);
        return Result.success("删除成功", null);
    }

    @PutMapping("/products/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication authentication) {
        Integer status = (Integer) body.get("status");
        if (status == null) {
            // 支持字符串状态
            String statusStr = (String) body.get("status");
            status = "ON_SALE".equals(statusStr) || "1".equals(statusStr) ? 1 : 0;
        }
        Product product = productMapper.selectById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        product.setStatus(status);
        productMapper.updateById(product);
        return Result.success("操作成功", null);
    }

    @GetMapping("/inventory")
    public Result<?> getInventory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        IPage<Inventory> result = inventoryService.listBySupplier(null, page, size);
        // 附带商品名称
        List<Map<String, Object>> records = result.getRecords().stream().map(inv -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", inv.getId());
            map.put("productId", inv.getProductId());
            map.put("quantity", inv.getStock());
            map.put("lockedQuantity", inv.getLockedStock());
            map.put("warningLine", inv.getWarningStock());
            Product p = productMapper.selectById(inv.getProductId());
            map.put("productName", p != null ? p.getName() : "未知商品");
            return map;
        }).toList();
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        return Result.success(data);
    }

    @PostMapping("/inventory/add")
    public Result<Void> addInventory(@RequestBody Map<String, Object> body, Authentication authentication) {
        Long productId = ((Number) body.get("productId")).longValue();
        Integer quantity = ((Number) body.get("quantity")).intValue();
        inventoryService.addStock(productId, quantity, "supplier-inbound");
        return Result.success("入库成功", null);
    }

    @PostMapping("/inventory/adjust")
    public Result<Void> adjustInventory(@RequestBody Map<String, Object> body, Authentication authentication) {
        Long productId = ((Number) body.get("productId")).longValue();
        Integer quantity = ((Number) body.get("quantity")).intValue();
        inventoryService.adjustStock(productId, quantity, "supplier-adjust");
        return Result.success("调整成功", null);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(Authentication authentication) {
        Map<String, Object> stats = new HashMap<>();
        long totalProducts = productMapper.selectCount(null);
        long onSaleProducts = productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1));
        long warningCount = inventoryService.getStockWarningProducts().size();
        stats.put("totalProducts", totalProducts);
        stats.put("onSaleProducts", onSaleProducts);
        stats.put("warningCount", warningCount);
        return Result.success(stats);
    }

    @GetMapping("/warning")
    public Result<List<Inventory>> getWarning(Authentication authentication) {
        return Result.success(inventoryService.getStockWarningProducts());
    }

    // ===== 采购订单 =====

    @GetMapping("/orders")
    public Result<?> getOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreatedAt);
        IPage<Order> result = orderMapper.selectPage(
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size), wrapper);

        // 为每个订单附加商品信息
        for (Order order : result.getRecords()) {
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
            order.setItems(items);
        }
        return Result.success(result);
    }

    @PutMapping("/orders/{id}/ship")
    public Result<Void> shipOrder(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Order order = orderMapper.selectById(id);
        if (order == null) return Result.error("订单不存在");
        if (order.getStatus() != 2) return Result.error("只能发货已接单的订单");
        order.setStatus(3);
        if (body.get("trackingNo") != null) order.setTrackingNo(body.get("trackingNo"));
        if (body.get("trackingCompany") != null) order.setTrackingCompany(body.get("trackingCompany"));
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success("发货成功", null);
    }
}
