package com.juntroy.dormdrop.controller;

import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.domain.Orders;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.AddOrdersRequest;
import com.juntroy.dormdrop.request.GetMyOrdersListRequest;
import com.juntroy.dormdrop.request.vo.GetOrdersListVo;
import com.juntroy.dormdrop.request.vo.GetOrdersVo;
import com.juntroy.dormdrop.request.vo.OrdersListVo;
import com.juntroy.dormdrop.service.GoodsService;
import com.juntroy.dormdrop.service.OrdersService;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController//转化成json格式返回
@RequestMapping("/orders") //http://localhost:80/orders
public class OrdersController {

    @Resource
    private OrdersService ordersService;
    @Resource
    private GoodsService goodsService;
    @Resource
    private UserService userService;

    /**
     * 添加订单
     * @author 谢智卓
     */
    @RequestMapping("/add")
    private BaseResponse<Boolean> addOrders(@RequestBody AddOrdersRequest addOrdersRequest , HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (addOrdersRequest == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ordersService.addOrders(addOrdersRequest, loginUser);
    }

    /**
     * 获取我的订单列表
     * @author 谢智卓
     */
    @RequestMapping("/myList")
    private BaseResponse<List<GetOrdersListVo>> getMyOrdersList(@RequestBody GetMyOrdersListRequest getMyOrdersListRequest , HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        Long userId = loginUser.getId();
        if (getMyOrdersListRequest == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String orderState = getMyOrdersListRequest.getOrderState();
        String goodsName = getMyOrdersListRequest.getGoodsName();
        return ordersService.getMyOrdersListByUserId(userId,orderState,goodsName);
    }

    /**
     * 订单详情
     * @author 谢智卓
     */
    @GetMapping("/detail")
    private BaseResponse<GetOrdersVo> detail(Integer id , HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (id == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ordersService.detail(id,loginUser);
    }

    /**
     * 支付订单
     * @author 谢智卓
     */
    @GetMapping("/pay")
    private BaseResponse<Boolean> pay(Integer id , HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (id == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ordersService.pay(id,loginUser);
    }

    /**
     * 获取商家的订单列表
     * @author 谢智卓
     */
    @RequestMapping("/merchantList")
    private BaseResponse<List<OrdersListVo>> getMerchantOrdersList(@RequestBody GetMyOrdersListRequest getMyOrdersListRequest , HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        Integer userRole = userService.getById(loginUser.getId()).getUserRole();
        if (userRole != 2){
            throw new BusinessException(ErrorCode.NO_AUTH, "无权限");
        }
        if (getMyOrdersListRequest == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String orderState = getMyOrdersListRequest.getOrderState();
        String goodsName = getMyOrdersListRequest.getGoodsName();
        return ordersService.getOrdersListByUserId(loginUser.getId(),orderState, goodsName);
    }

    /**
     * 取消订单
     * @author 谢智卓
     */
    @GetMapping("/cancel")
    private BaseResponse<Boolean> cancel(Integer id , HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (id == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ordersService.cancel(id,loginUser);
    }

    /**
     * 确认收货
     * @author 谢智卓
     */
    @GetMapping("/confirm")
    private BaseResponse<Boolean> confirm(Integer id , HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (id == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ordersService.confirm(id,loginUser);
    }
    /**
     * 商家修改订单
     * @author 谢智卓
     */
    @GetMapping("/update")
    private BaseResponse<Boolean> update(Integer id , HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null){
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (id == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ordersService.updateOrder(id,loginUser);

    }

    /**
     * 商家拍照送达（上传送达照片并发送到聊天框）
     */
    @PostMapping("/deliver")
    public BaseResponse<Boolean> deliver(@RequestParam("id") Integer id,
                                         @RequestParam("file") MultipartFile file,
                                         HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ordersService.deliverWithPhoto(id, loginUser, file);
    }
}
