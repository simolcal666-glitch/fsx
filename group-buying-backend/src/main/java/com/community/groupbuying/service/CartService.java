package com.community.groupbuying.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.community.groupbuying.dto.CartVO;
import com.community.groupbuying.entity.Cart;

import java.util.List;

public interface CartService extends IService<Cart> {
    List<CartVO> listByUserId(Long userId);
    Cart add(Long userId, Long productId, int quantity);
    Cart updateQuantity(Long id, Long userId, int quantity);
    void delete(Long id, Long userId);
    void clear(Long userId);
    void checkAll(Long userId, int checked);
}
