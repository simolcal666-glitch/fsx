package com.community.groupbuying.service;

import com.community.groupbuying.entity.PaymentRecord;

public interface PaymentService {
    PaymentRecord pay(Long orderId, Integer payType);
    void refund(Long orderId);
}
