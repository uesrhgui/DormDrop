package com.juntroy.dormdrop.service;

import com.juntroy.dormdrop.ai.vo.UserOrdersByAi;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.domain.Orders;
import com.baomidou.mybatisplus.extension.service.IService;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.request.AddOrdersRequest;
import com.juntroy.dormdrop.request.vo.GetOrdersListVo;
import com.juntroy.dormdrop.request.vo.GetOrdersVo;
import com.juntroy.dormdrop.request.vo.OrdersListVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
* @author juntroy
* @description 针对表【orders】的数据库操作Service
* @createDate 2025-11-19 15:45:43
*/
public interface OrdersService extends IService<Orders> {

    BaseResponse<Boolean> addOrders(AddOrdersRequest addOrdersRequest, User loginUser);

    BaseResponse<List<GetOrdersListVo>> getMyOrdersListByUserId(Long userId, String orderState, String goodsName);

    BaseResponse<Boolean> cancel(Integer id, User loginUser);

    BaseResponse<Boolean> confirm(Integer id, User loginUser);

    BaseResponse<Boolean> updateOrder(Integer id, User loginUser);

    BaseResponse<Boolean> pay(Integer id, User loginUser);

    BaseResponse<GetOrdersVo> detail(Integer id, User loginUser);

    BaseResponse<List<OrdersListVo>> getOrdersListByUserId(Long id, String orderState, String goodsName);

    List<UserOrdersByAi> getUserOedersByAi(Long userId);

    /**
     * 商家拍照送达：上传照片并发送到聊天框，同时将订单更新为已送达
     */
    BaseResponse<Boolean> deliverWithPhoto(Integer id, User loginUser, MultipartFile file);
}
