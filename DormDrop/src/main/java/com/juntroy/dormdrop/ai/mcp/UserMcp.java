package com.juntroy.dormdrop.ai.mcp;

import com.juntroy.dormdrop.ai.vo.UserOrdersByAi;
import com.juntroy.dormdrop.service.OrdersService;
import jakarta.annotation.Resource;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Component
public class UserMcp {
    @Resource
    private OrdersService ordersService;

    @Tool(description = "获取用户的历史订单")
    public List<UserOrdersByAi> getUserHistoryOrders(@ToolParam(description = "用户ID") Long userId) {
        List<UserOrdersByAi> userOedersByAi = ordersService.getUserOedersByAi(userId);
        return userOedersByAi;
    }
}
