package com.community.groupbuying.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LeaderApplyRequest {
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    @NotBlank(message = "社区名称不能为空")
    private String communityName;

    @NotBlank(message = "详细地址不能为空")
    private String address;

    private String reason;
    private BigDecimal commissionRate;
    private String communityRange;
}
