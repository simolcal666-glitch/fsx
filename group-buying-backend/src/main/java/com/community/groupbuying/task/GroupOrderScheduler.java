package com.community.groupbuying.task;

import com.community.groupbuying.service.GroupOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GroupOrderScheduler {

    private final GroupOrderService groupOrderService;

    @Scheduled(fixedRate = 60000)
    public void checkExpiredGroups() {
        try {
            groupOrderService.processExpiredGroups();
        } catch (Exception e) {
            log.error("处理过期拼团失败", e);
        }
    }
}
