package com.community.groupbuying.controller;

import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.PaymentRecord;
import com.community.groupbuying.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/pay")
    public Result<PaymentRecord> pay(@RequestBody Map<String, Object> params) {
        Long orderId = ((Number) params.get("orderId")).longValue();
        Object payTypeObj = params.get("payType");
        Integer payType = 1; // 默认微信
        if (payTypeObj != null) {
            if (payTypeObj instanceof Number) {
                payType = ((Number) payTypeObj).intValue();
            } else {
                String pt = payTypeObj.toString();
                payType = switch (pt) {
                    case "wechat" -> 1;
                    case "alipay" -> 2;
                    case "cash" -> 3;
                    default -> { try { yield Integer.parseInt(pt); } catch (Exception e) { yield 1; } }
                };
            }
        }
        PaymentRecord record = paymentService.pay(orderId, payType);
        return Result.success("支付成功", record);
    }

    @PostMapping("/{orderId}/refund")
    public Result<Void> refund(@PathVariable Long orderId) {
        paymentService.refund(orderId);
        return Result.success("退款申请已提交", null);
    }
}
