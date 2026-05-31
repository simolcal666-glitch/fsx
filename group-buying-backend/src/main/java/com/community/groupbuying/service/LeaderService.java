package com.community.groupbuying.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.community.groupbuying.dto.LeaderApplyRequest;
import com.community.groupbuying.entity.LeaderInfo;

public interface LeaderService extends IService<LeaderInfo> {
    LeaderInfo apply(LeaderApplyRequest request, Long userId);
    LeaderInfo audit(Long leaderId, Integer status, String rejectReason);
    LeaderInfo getByUserId(Long userId);
}
