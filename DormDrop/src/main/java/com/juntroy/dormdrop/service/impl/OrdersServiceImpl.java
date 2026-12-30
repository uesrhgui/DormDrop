package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juntroy.dormdrop.ai.vo.UserOrdersByAi;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.domain.Orders;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.AddOrdersRequest;
import com.juntroy.dormdrop.request.vo.GetOrdersListVo;
import com.juntroy.dormdrop.request.vo.GetOrdersVo;
import com.juntroy.dormdrop.request.vo.OrdersListVo;
import com.juntroy.dormdrop.service.ChatService;
import com.juntroy.dormdrop.service.GoodsService;
import com.juntroy.dormdrop.service.OrdersService;
import com.juntroy.dormdrop.mapper.OrdersMapper;
import com.juntroy.dormdrop.service.UserService;
import com.juntroy.dormdrop.util.imgUploadUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
* @author juntroy
* @description 针对表【orders】的数据库操作Service实现
* @createDate 2025-11-19 15:45:43
*/
@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders>
    implements OrdersService{
    @Resource
    private GoodsService goodsService;
    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private UserService userService;
    @Resource
    private ChatService chatService;

    @Override
    public BaseResponse<Boolean> addOrders(AddOrdersRequest addOrdersRequest, User loginUser) {
        Integer goodsId = addOrdersRequest.getGoodsId();
        Goods byId = goodsService.getById(goodsId);
        if (byId == null){
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }
        if (Objects.equals(byId.getMerchantId(), loginUser.getId())){
            throw new BusinessException(ErrorCode.NO_AUTH, "不能购买自己的商品");
        }
        if (byId.getStatus() == 1){
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "商品已下架");
        }
        if (addOrdersRequest.getOrderNum() <= 0 ){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品数量错误");
        }
        if (byId.getRemainNum() < addOrdersRequest.getOrderNum()){
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "商品库存不足");
        }
        if (addOrdersRequest.getAddress() == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "地址ID错误");
        }
        Orders orders = new Orders();
        orders.setUserId(loginUser.getId());
        orders.setGoodsId(goodsId);
        orders.setOrderNum(addOrdersRequest.getOrderNum());
        orders.setTotalPrice(byId.getGoodsPrice().multiply(new BigDecimal(addOrdersRequest.getOrderNum())));
        orders.setAddress(addOrdersRequest.getAddress());
        orders.setMerchantId(byId.getMerchantId());
        orders.setRemark(addOrdersRequest.getRemark());
        boolean save = this.save(orders);
        byId.setRemainNum(byId.getRemainNum() - addOrdersRequest.getOrderNum());
        boolean b = goodsService.updateById(byId);
        return ResultUtils.success(save && b);
    }

    @Override
    public BaseResponse<List<GetOrdersListVo>> getMyOrdersListByUserId(Long userId, String orderState, String goodsName) {
        QueryWrapper<Orders> ordersQueryWrapper = new QueryWrapper<>();
        ordersQueryWrapper.eq("userId", userId);
        if (orderState != null) {
            ordersQueryWrapper.eq("orderState", orderState);
        }

        buildOrdersQueryWrapperByGoodsName(ordersQueryWrapper, goodsName, goodsService);

        List<Orders> list = this.list(ordersQueryWrapper);
        List<GetOrdersListVo> getOrdersListVos = new ArrayList<>();
        User byId ;
        Goods goods ;
        for (Orders orders : list){
            GetOrdersListVo getOrdersListVo = new GetOrdersListVo();
            byId = userService.getById(orders.getMerchantId());
            goods =goodsService.getById(orders.getGoodsId());
            getOrdersListVo.setId(orders.getId());
            getOrdersListVo.setTotalPrice(orders.getTotalPrice());
            getOrdersListVo.setOrderState(orders.getOrderState());
            getOrdersListVo.setGoodsName(goods.getGoodsName());
            getOrdersListVo.setGoodsImg(goods.getGoodsImg());
            getOrdersListVo.setOrderNum(orders.getOrderNum());
            getOrdersListVo.setMerchantName(byId.getUsername());
            getOrdersListVo.setMerchantImg(byId.getAvatarUrl());
            getOrdersListVo.setGoodsDesc(goods.getGoodsDesc());
            getOrdersListVos.add(getOrdersListVo);
        }
        return ResultUtils.success(getOrdersListVos);
    }

    @Override
    public BaseResponse<Boolean> cancel(Integer id, User loginUser) {
        Orders orders = this.getById(id);
        if (orders == null){
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!Objects.equals(orders.getUserId(), loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH, "没有权限");
        }
        // 不能取消
        if (!orders.getOrderState().equals("待付款") && !orders.getOrderState().equals("待发货")){
            throw new BusinessException(ErrorCode.OPERATION_ERROR, orders.getOrderState() + "状态不能取消");
        }
        Goods byId = goodsService.getById(orders.getGoodsId());
        byId.setRemainNum(byId.getRemainNum() + orders.getOrderNum());
        goodsService.updateById(byId);
        return ResultUtils.success(ordersMapper.cancel(id));
    }

    @Override
    public BaseResponse<Boolean> confirm(Integer id, User loginUser) {
        Orders orders = this.getById(id);
        if (orders == null){
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!Objects.equals(orders.getUserId(), loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH, "没有权限");
        }
        if (!orders.getOrderState().equals("已送达")){
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单未送达");
        }
        Goods byId = goodsService.getById(orders.getGoodsId());
        byId.setSoldNum(byId.getSoldNum() + orders.getOrderNum());
        goodsService.updateById(byId);
        return ResultUtils.success(ordersMapper.confirm(id));
    }

    @Override
    public BaseResponse<Boolean> updateOrder(Integer id, User loginUser) {
        Orders orders = this.getById(id);
        if (orders == null){
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!Objects.equals(orders.getMerchantId(), loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH, "没有权限");
        }
        if (orders.getOrderState().equals("待发货")){
            orders.setOrderState("配送中");
        }else if (orders.getOrderState().equals("配送中")){
            orders.setOrderState("已送达");
        } else {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单状态不能修改");
        }
        return ResultUtils.success(this.updateById(orders));
    }

    @Override
    public BaseResponse<Boolean> pay(Integer id, User loginUser) {
        Orders orders = this.getById(id);
        if (orders == null){
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!Objects.equals(orders.getUserId(), loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH, "没有权限");
        }
        if (!orders.getOrderState().equals("待付款")){
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单状态不能支付");
        }
        return ResultUtils.success(ordersMapper.pay(id));
    }

    @Override
    public BaseResponse<GetOrdersVo> detail(Integer id, User loginUser) {
        Orders orders = ordersMapper.selectById(id);
        Goods byId = goodsService.getById(orders.getGoodsId());
        if (byId == null){
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }
        if (!Objects.equals(orders.getUserId(), loginUser.getId())){
            throw new BusinessException(ErrorCode.NO_AUTH, "没有权限");
        }
        User merchant = userService.getById(byId.getMerchantId());


        GetOrdersVo getOrdersVo = new GetOrdersVo();
        getOrdersVo.setId(orders.getId());
        getOrdersVo.setGoodsName(byId.getGoodsName());
        getOrdersVo.setGoodsImg(byId.getGoodsImg());
        getOrdersVo.setOrderNum(orders.getOrderNum());
        getOrdersVo.setTotalPrice(orders.getTotalPrice());
        getOrdersVo.setAddress(orders.getAddress());
        getOrdersVo.setMerchantName(merchant.getUsername());
        getOrdersVo.setMerchantImg(merchant.getAvatarUrl());
        getOrdersVo.setOrderTime(orders.getOrderTime());
        getOrdersVo.setPayTime(orders.getPayTime());
        getOrdersVo.setFinishTime(orders.getFinishTime());
        getOrdersVo.setOrderState(orders.getOrderState());
        getOrdersVo.setRemark(orders.getRemark());
        getOrdersVo.setGoodsId(byId.getId());

        return ResultUtils.success(getOrdersVo);
    }

    @Override
    public BaseResponse<List<OrdersListVo>> getOrdersListByUserId(Long userId, String orderState, String goodsName) {
        QueryWrapper<Orders> ordersQueryWrapper = new QueryWrapper<>();
        ordersQueryWrapper.eq("merchantId", userId);
        if (orderState != null && !orderState.isEmpty()) {
            ordersQueryWrapper.eq("orderState", orderState);
        }

        buildOrdersQueryWrapperByGoodsName(ordersQueryWrapper, goodsName, goodsService);

        List<Orders> list = this.list(ordersQueryWrapper);
        List<OrdersListVo> getOrdersListVos = new ArrayList<>();
        User user ;
        Goods goods ;
        for (Orders orders : list){
            OrdersListVo getOrdersListVo = new OrdersListVo();
            user = userService.getById(orders.getUserId());
            goods =goodsService.getById(orders.getGoodsId());
            getOrdersListVo.setId(orders.getId());
            getOrdersListVo.setTotalPrice(orders.getTotalPrice());
            getOrdersListVo.setOrderState(orders.getOrderState());
            getOrdersListVo.setGoodsName(goods.getGoodsName());
            getOrdersListVo.setGoodsImg(goods.getGoodsImg());
            getOrdersListVo.setOrderNum(orders.getOrderNum());
            getOrdersListVo.setUserName(user.getUsername());
            getOrdersListVo.setUserImg(user.getAvatarUrl());
            getOrdersListVo.setAddress(orders.getAddress());
            getOrdersListVo.setRemark(orders.getRemark());
            getOrdersListVo.setOrderTime(orders.getOrderTime());
            getOrdersListVo.setPayTime(orders.getPayTime());
            getOrdersListVo.setFinishTime(orders.getFinishTime());
            getOrdersListVos.add(getOrdersListVo);
        }
        return ResultUtils.success(getOrdersListVos);
    }

    @Override
    public List<UserOrdersByAi> getUserOedersByAi(Long userId) {
        QueryWrapper<Orders> ordersQueryWrapper = new QueryWrapper<>();
        ordersQueryWrapper.eq("userId", userId);

        List<Orders> list = this.list(ordersQueryWrapper);
        ArrayList<UserOrdersByAi> userOrdersByAis = new ArrayList<>();

        for (Orders orders : list){
            Goods goods = goodsService.getById(orders.getGoodsId());
            User user = userService.getById(goods.getMerchantId());
            UserOrdersByAi userOrdersByAi = new UserOrdersByAi();
            userOrdersByAi.setGoodsName(goods.getGoodsName());
            userOrdersByAi.setOrderNum(orders.getOrderNum());
            userOrdersByAi.setTotalPrice(orders.getTotalPrice());
            userOrdersByAi.setAddress(orders.getAddress());
            userOrdersByAi.setOrderTime(orders.getOrderTime());
            userOrdersByAi.setPayTime(orders.getPayTime());
            userOrdersByAi.setMerchantName(user.getUsername());
            userOrdersByAi.setOrderStatus(orders.getOrderState());
            userOrdersByAis.add(userOrdersByAi);
        }
        return userOrdersByAis;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Boolean> deliverWithPhoto(Integer id, User loginUser, MultipartFile file) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "订单ID不能为空");
        }
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传送达照片");
        }
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传图片文件");
        }
        Orders orders = this.getById(id);
        if (orders == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!Objects.equals(orders.getMerchantId(), loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH, "没有权限");
        }
        if (!"配送中".equals(orders.getOrderState())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单状态不能修改");
        }
        String imageUrl = imgUploadUtil.handleChatFileUpload(loginUser.getId(), file);
        Integer conversationId = chatService.getOrCreateConversation(orders.getUserId(), loginUser.getId());
        chatService.sendImageToConversation(loginUser.getId(), conversationId, imageUrl);
        QueryWrapper<Orders> updateWrapper = new QueryWrapper<>();
        updateWrapper.eq("id", id);
        updateWrapper.eq("orderState", "配送中");
        Orders updateOrder = new Orders();
        updateOrder.setOrderState("已送达");
        if (!this.update(updateOrder, updateWrapper)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单状态不能修改");
        }
        return ResultUtils.success(true);
    }

    // 新增复用方法
    private void buildOrdersQueryWrapperByGoodsName(QueryWrapper<Orders> ordersQueryWrapper, String goodsName, GoodsService goodsService) {
        if (goodsName != null) {
            QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
            goodsQueryWrapper.like("goodsName", goodsName);
            List<Goods> list = goodsService.list(goodsQueryWrapper);
            // 拿到所有商品ID
            List<Integer> goodsIds = new ArrayList<>();
            if (list != null && !list.isEmpty()) {
                for (Goods goods : list) {
                    goodsIds.add(goods.getId());
                }
                ordersQueryWrapper.in("goodsId", goodsIds);
            } else {
                // 如果没有匹配的商品，则设置一个永远不成立的条件，确保查不到数据
                ordersQueryWrapper.eq("id", -1);
            }
        }
    }

}




