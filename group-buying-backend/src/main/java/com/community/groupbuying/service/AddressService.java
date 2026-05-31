package com.community.groupbuying.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.community.groupbuying.dto.AddressRequest;
import com.community.groupbuying.entity.Address;

import java.util.List;

public interface AddressService extends IService<Address> {
    List<Address> listByUserId(Long userId);
    Address add(AddressRequest request, Long userId);
    Address update(Long id, AddressRequest request, Long userId);
    void delete(Long id, Long userId);
    void setDefault(Long id, Long userId);
}
