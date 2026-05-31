package com.community.groupbuying.controller;

import com.community.groupbuying.dto.CartAddRequest;
import com.community.groupbuying.dto.CartQuantityRequest;
import com.community.groupbuying.dto.CartVO;
import com.community.groupbuying.entity.Cart;
import com.community.groupbuying.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> list(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<CartVO> carts = cartService.listByUserId(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", carts);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> add(
            @RequestBody CartAddRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Cart cart = cartService.add(userId, request.getProductId(), request.getQuantity() != null ? request.getQuantity() : 1);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "添加成功");
        result.put("data", cart);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/quantity")
    public ResponseEntity<Map<String, Object>> updateQuantity(
            @PathVariable Long id,
            @RequestBody CartQuantityRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Cart cart = cartService.updateQuantity(id, userId, request.getQuantity());

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "更新成功");
        result.put("data", cart);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.delete(id, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "删除成功");
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clear(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.clear(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "清空成功");
        return ResponseEntity.ok(result);
    }

    @PutMapping("/check-all")
    public ResponseEntity<Map<String, Object>> checkAll(
            @RequestParam int checked,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        cartService.checkAll(userId, checked);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "操作成功");
        return ResponseEntity.ok(result);
    }
}
