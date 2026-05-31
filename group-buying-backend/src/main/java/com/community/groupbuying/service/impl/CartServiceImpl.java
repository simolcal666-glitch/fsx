package com.community.groupbuying.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.groupbuying.dto.CartVO;
import com.community.groupbuying.entity.Cart;
import com.community.groupbuying.entity.Product;
import com.community.groupbuying.mapper.CartMapper;
import com.community.groupbuying.mapper.ProductMapper;
import com.community.groupbuying.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    @Override
    public List<CartVO> listByUserId(Long userId) {
        List<Cart> carts = cartMapper.selectList(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .orderByDesc(Cart::getCreateTime)
        );
        if (carts.isEmpty()) {
            return Collections.emptyList();
        }

        // Batch load products
        List<Long> productIds = carts.stream().map(Cart::getProductId).distinct().collect(Collectors.toList());
        List<Product> products = productMapper.selectBatchIds(productIds);
        Map<Long, Product> productMap = products.stream().collect(Collectors.toMap(Product::getId, p -> p));

        return carts.stream().map(cart -> {
            Product product = productMap.get(cart.getProductId());
            CartVO vo = new CartVO();
            vo.setId(cart.getId());
            vo.setUserId(cart.getUserId());
            vo.setProductId(cart.getProductId());
            vo.setQuantity(cart.getQuantity());
            vo.setChecked(cart.getChecked());
            vo.setSelected(cart.getChecked() != null && cart.getChecked() == 1);
            vo.setCreateTime(cart.getCreateTime());
            if (product != null) {
                vo.setProductName(product.getName());
                vo.setProductImage(product.getMainImage());
                vo.setPrice(product.getGroupPrice());
                vo.setStock(product.getStock());
                vo.setTotalPrice(product.getGroupPrice().multiply(new java.math.BigDecimal(cart.getQuantity())));
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Cart add(Long userId, Long productId, int quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new RuntimeException("商品不存在或已下架");
        }

        Cart existing = cartMapper.selectOne(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getProductId, productId)
        );

        if (existing != null) {
            int newQuantity = existing.getQuantity() + quantity;
            if (newQuantity > product.getStock()) {
                throw new RuntimeException("库存不足");
            }
            existing.setQuantity(newQuantity);
            existing.setUpdateTime(LocalDateTime.now());
            cartMapper.updateById(existing);
            return existing;
        }

        if (quantity > product.getStock()) {
            throw new RuntimeException("库存不足");
        }

        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(productId);
        cart.setQuantity(quantity);
        cart.setChecked(1);
        cart.setCreateTime(LocalDateTime.now());
        cart.setUpdateTime(LocalDateTime.now());

        cartMapper.insert(cart);
        return cart;
    }

    @Override
    @Transactional
    public Cart updateQuantity(Long id, Long userId, int quantity) {
        Cart cart = cartMapper.selectById(id);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new RuntimeException("购物车项不存在");
        }

        Product product = productMapper.selectById(cart.getProductId());
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        if (quantity > product.getStock()) {
            throw new RuntimeException("库存不足");
        }

        cart.setQuantity(quantity);
        cart.setUpdateTime(LocalDateTime.now());
        cartMapper.updateById(cart);
        return cart;
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        Cart cart = cartMapper.selectById(id);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new RuntimeException("购物车项不存在");
        }
        cartMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void clear(Long userId) {
        cartMapper.delete(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
        );
    }

    @Override
    @Transactional
    public void checkAll(Long userId, int checked) {
        Cart update = new Cart();
        update.setChecked(checked);
        cartMapper.update(update,
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
        );
    }
}
