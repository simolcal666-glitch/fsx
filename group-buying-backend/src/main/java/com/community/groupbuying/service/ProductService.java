package com.community.groupbuying.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.community.groupbuying.dto.ProductRequest;
import com.community.groupbuying.entity.Product;

public interface ProductService extends IService<Product> {
    IPage<Product> pageList(int page, int size, Long categoryId, String keyword);
    Product add(ProductRequest request);
    Product update(Long id, ProductRequest request);
    void delete(Long id);
    void updateStock(Long id, int quantity);
}
