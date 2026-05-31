package com.community.groupbuying.controller;

import com.community.groupbuying.dto.AddressRequest;
import com.community.groupbuying.entity.Address;
import com.community.groupbuying.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> list(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<Address> addresses = addressService.listByUserId(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", addresses);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> add(
            @Valid @RequestBody AddressRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Address address = addressService.add(request, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "添加成功");
        result.put("data", address);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Address address = addressService.update(id, request, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "更新成功");
        result.put("data", address);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        addressService.delete(id, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "删除成功");
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/default")
    public ResponseEntity<Map<String, Object>> setDefault(
            @PathVariable Long id,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        addressService.setDefault(id, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "设置默认地址成功");
        return ResponseEntity.ok(result);
    }
}
