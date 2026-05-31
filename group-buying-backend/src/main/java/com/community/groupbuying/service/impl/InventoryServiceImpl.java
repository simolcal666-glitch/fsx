package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupbuying.entity.Inventory;
import com.community.groupbuying.entity.InventoryLog;
import com.community.groupbuying.entity.Product;
import com.community.groupbuying.entity.Role;
import com.community.groupbuying.entity.UserRole;
import com.community.groupbuying.mapper.*;
import com.community.groupbuying.service.InventoryService;
import com.community.groupbuying.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryMapper inventoryMapper;
    private final InventoryLogMapper inventoryLogMapper;
    private final ProductMapper productMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final NotificationMapper notificationMapper;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public void deductStock(Long productId, Integer quantity) {
        Inventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, productId)
        );
        if (inventory == null || inventory.getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }

        int beforeStock = inventory.getStock();
        // 原子扣减：stock -= quantity, locked_stock += quantity
        int rows = inventoryMapper.update(null,
                new LambdaUpdateWrapper<Inventory>()
                        .eq(Inventory::getProductId, productId)
                        .ge(Inventory::getStock, quantity)
                        .setSql("stock = stock - " + quantity)
                        .setSql("locked_stock = locked_stock + " + quantity)
        );

        if (rows > 0) {
            InventoryLog log = new InventoryLog();
            log.setProductId(productId);
            log.setChangeType(2); // 出库
            log.setQuantity(quantity);
            log.setBeforeStock(beforeStock);
            log.setAfterStock(beforeStock - quantity);
            log.setCreateTime(LocalDateTime.now());
            inventoryLogMapper.insert(log);

            // 扣减后检查库存预警
            Inventory updated = inventoryMapper.selectOne(
                    new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, productId)
            );
            if (updated != null && updated.getStock() <= updated.getWarningStock()) {
                sendStockWarningToAdmins(productId, updated.getStock());
            }
        } else {
            throw new RuntimeException("库存扣减失败");
        }
    }

    @Override
    @Transactional
    public void releaseStock(Long productId, Integer quantity) {
        Inventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, productId)
        );
        if (inventory == null) {
            throw new RuntimeException("库存记录不存在");
        }

        int beforeStock = inventory.getStock();
        inventory.setLockedStock(inventory.getLockedStock() - quantity);
        inventory.setStock(inventory.getStock() + quantity);
        inventory.setUpdateTime(LocalDateTime.now());
        inventoryMapper.updateById(inventory);

        InventoryLog log = new InventoryLog();
        log.setProductId(productId);
        log.setChangeType(4); // 释放
        log.setQuantity(quantity);
        log.setBeforeStock(beforeStock);
        log.setAfterStock(inventory.getStock());
        log.setCreateTime(LocalDateTime.now());
        inventoryLogMapper.insert(log);
    }

    @Override
    public Inventory getInventory(Long productId) {
        return inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, productId)
        );
    }

    @Override
    @Transactional
    public void addStock(Long productId, Integer quantity, String remark) {
        Inventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, productId)
        );

        int beforeStock;
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setProductId(productId);
            inventory.setStock(quantity);
            inventory.setLockedStock(0);
            inventory.setWarningStock(10);
            inventory.setUpdateTime(LocalDateTime.now());
            inventoryMapper.insert(inventory);
            beforeStock = 0;
        } else {
            beforeStock = inventory.getStock();
            inventory.setStock(beforeStock + quantity);
            inventory.setUpdateTime(LocalDateTime.now());
            inventoryMapper.updateById(inventory);
        }

        InventoryLog log = new InventoryLog();
        log.setProductId(productId);
        log.setChangeType(1); // 入库
        log.setQuantity(quantity);
        log.setBeforeStock(beforeStock);
        log.setAfterStock(beforeStock + quantity);
        log.setRemark(remark);
        log.setCreateTime(LocalDateTime.now());
        inventoryLogMapper.insert(log);
    }

    @Override
    @Transactional
    public void adjustStock(Long productId, Integer quantity, String remark) {
        Inventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, productId)
        );
        if (inventory == null) {
            throw new RuntimeException("库存记录不存在");
        }

        int beforeStock = inventory.getStock();
        inventory.setStock(beforeStock + quantity);
        inventory.setUpdateTime(LocalDateTime.now());
        inventoryMapper.updateById(inventory);

        InventoryLog log = new InventoryLog();
        log.setProductId(productId);
        log.setChangeType(quantity > 0 ? 1 : 2); // 正数入库/负数出库
        log.setQuantity(Math.abs(quantity));
        log.setBeforeStock(beforeStock);
        log.setAfterStock(beforeStock + quantity);
        log.setRemark(remark);
        log.setCreateTime(LocalDateTime.now());
        inventoryLogMapper.insert(log);

        // 调减后检查预警
        if (inventory.getStock() <= inventory.getWarningStock()) {
            sendStockWarningToAdmins(productId, inventory.getStock());
        }
    }

    @Override
    public List<Inventory> getStockWarningProducts() {
        try {
            LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
            // 使用更安全的方式比较
            wrapper.le(Inventory::getStock, 10); // 默认预警值
            return inventoryMapper.selectList(wrapper);
        } catch (Exception e) {
            log.warn("获取低库存商品失败，返回空列表", e);
            return List.of();
        }
    }

    @Override
    public IPage<Inventory> listBySupplier(Long supplierId, int page, int size) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Inventory::getStock);
        return inventoryMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public IPage<InventoryLog> getLogs(Long productId, int page, int size) {
        LambdaQueryWrapper<InventoryLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryLog::getProductId, productId);
        wrapper.orderByDesc(InventoryLog::getCreateTime);
        return inventoryLogMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 向所有管理员发送库存预警通知
     */
    private void sendStockWarningToAdmins(Long productId, int currentStock) {
        // 查找商品名称
        Product product = productMapper.selectById(productId);
        String productName = product != null ? product.getName() : "商品(ID:" + productId + ")";

        // 避免重复通知：检查24小时内是否已对该商品发过预警
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        List<com.community.groupbuying.entity.Notification> recent = notificationMapper.selectList(
                new LambdaQueryWrapper<com.community.groupbuying.entity.Notification>()
                        .eq(com.community.groupbuying.entity.Notification::getRelatedId, productId)
                        .eq(com.community.groupbuying.entity.Notification::getType, 1)
                        .like(com.community.groupbuying.entity.Notification::getTitle, "库存预警")
                        .ge(com.community.groupbuying.entity.Notification::getCreateTime, since)
        );
        if (!recent.isEmpty()) {
            return; // 24小时内已通知过
        }

        // 查找所有管理员用户
        Role adminRole = roleMapper.selectOne(
                new LambdaQueryWrapper<Role>().eq(Role::getName, "管理员")
        );
        if (adminRole == null) return;

        List<UserRole> adminUserRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, adminRole.getId())
        );

        String title = "库存预警 - " + productName;
        String content = "商品「" + productName + "」当前库存仅剩 " + currentStock + " 件，请及时补货！";

        for (UserRole ur : adminUserRoles) {
            notificationService.createNotification(ur.getUserId(), title, content, 1, productId);
        }
    }

    /**
     * 定时任务调用：扫描所有低库存商品并发送预警
     */
    public void scanAndNotifyLowStock() {
        try {
            List<Inventory> warnings = getStockWarningProducts();
            log.info("扫描到 {} 个低库存商品", warnings.size());
            for (Inventory inv : warnings) {
                try {
                    sendStockWarningToAdmins(inv.getProductId(), inv.getStock());
                } catch (Exception e) {
                    log.warn("处理商品 {} 库存预警失败", inv.getProductId(), e);
                }
            }
        } catch (Exception e) {
            log.error("扫描低库存商品异常", e);
            // 不抛出异常，让定时任务继续运行
        }
    }
}
