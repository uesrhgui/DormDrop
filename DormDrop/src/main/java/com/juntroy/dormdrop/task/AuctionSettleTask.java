package com.juntroy.dormdrop.task;

import com.juntroy.dormdrop.service.AuctionService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 拍卖到期自动结算定时任务
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Component
@Slf4j
public class AuctionSettleTask {

    @Resource
    private AuctionService auctionService;

    /**
     * 每10秒扫描一次到期的拍卖并自动结算
     */
    @Scheduled(fixedDelay = 10000)
    public void settleExpiredAuctions() {
        try {
            auctionService.settleExpiredAuctions();
        } catch (Exception e) {
            log.error("拍卖到期自动结算失败: {}", e.getMessage(), e);
        }
    }
}
