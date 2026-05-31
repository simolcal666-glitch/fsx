package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.groupbuying.dto.ProductRequest;
import com.community.groupbuying.entity.Product;
import com.community.groupbuying.mapper.ProductMapper;
import com.community.groupbuying.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final ProductMapper productMapper;

    @Override
    public IPage<Product> pageList(int page, int size, Long categoryId, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getName, keyword);
        }

        wrapper.orderByDesc(Product::getCreateTime);

        return productMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public Product add(ProductRequest request) {
        Product product = new Product();
        product.setCategoryId(request.getCategoryId());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setGroupPrice(request.getGroupPrice());
        product.setStock(request.getStock());
        product.setSales(0);
        product.setUnit(request.getUnit());
        product.setMainImage(request.getMainImage());
        product.setImages(request.getImages());
        product.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());

        productMapper.insert(product);
        return product;
    }

    @Override
    @Transactional
    public Product update(Long id, ProductRequest request) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        product.setCategoryId(request.getCategoryId());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setGroupPrice(request.getGroupPrice());
        product.setStock(request.getStock());
        product.setUnit(request.getUnit());
        product.setMainImage(request.getMainImage());
        product.setImages(request.getImages());
        if (request.getStatus() != null) {
            product.setStatus(request.getStatus());
        }
        product.setUpdateTime(LocalDateTime.now());

        productMapper.updateById(product);
        return product;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        productMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStock(Long id, int quantity) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        int newStock = product.getStock() + quantity;
        if (newStock < 0) {
            throw new RuntimeException("库存不足");
        }

        product.setStock(newStock);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateById(product);
    }
}
