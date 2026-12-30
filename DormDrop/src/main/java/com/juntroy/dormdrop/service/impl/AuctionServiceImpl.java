package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.contant.UserConstant;
import com.juntroy.dormdrop.domain.AuctionBid;
import com.juntroy.dormdrop.domain.AuctionItem;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.domain.Orders;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.mapper.AuctionBidMapper;
import com.juntroy.dormdrop.mapper.AuctionItemMapper;
import com.juntroy.dormdrop.mapper.GoodsMapper;
import com.juntroy.dormdrop.mapper.OrdersMapper;
import com.juntroy.dormdrop.mapper.UserMapper;
import com.juntroy.dormdrop.request.AuctionAddRequest;
import com.juntroy.dormdrop.request.AuctionBidRequest;
import com.juntroy.dormdrop.request.AuctionListRequest;
import com.juntroy.dormdrop.request.vo.AuctionBidVo;
import com.juntroy.dormdrop.request.vo.AuctionItemVo;
import com.juntroy.dormdrop.service.AuctionService;
import com.juntroy.dormdrop.util.imgUploadUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 拍卖Service实现
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Service
public class AuctionServiceImpl implements AuctionService {

    private static final String STATUS_ONGOING = "进行中";

    private static final String STATUS_SOLD = "已成交";

    private static final String STATUS_UNSOLD = "已流拍";

    @Resource
    private AuctionItemMapper auctionItemMapper;
    @Resource
    private AuctionBidMapper auctionBidMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private OrdersMapper ordersMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Page<AuctionItemVo> list(Long userId, AuctionListRequest request) {
        doSettleExpired();
        int pageNum = request == null ? 1 : request.getPageNum();
        int pageSize = request == null ? 10 : request.getPageSize();
        if (pageNum <= 0 || pageSize <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数长度错误");
        }
        if (pageSize > 50) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求页面长度过长");
        }
        QueryWrapper<AuctionItem> queryWrapper = new QueryWrapper<>();
        if (request != null) {
            if (StringUtils.isNotBlank(request.getStatus())) {
                queryWrapper.eq("status", request.getStatus());
            }
            if (StringUtils.isNotBlank(request.getKeyword())) {
                String keyword = request.getKeyword().trim();
                queryWrapper.and(wrapper -> wrapper.like("goodsName", keyword).or().like("goodsDesc", keyword));
            }
            if (Boolean.TRUE.equals(request.getOnlyMine()) && userId != null) {
                queryWrapper.eq("merchantId", userId);
            }
        }
        queryWrapper.orderByDesc("createTime");
        queryWrapper.orderByDesc("id");
        Page<AuctionItem> itemPage = new Page<>(pageNum, pageSize);
        auctionItemMapper.selectPage(itemPage, queryWrapper);
        Map<Long, User> userCache = new HashMap<>();
        List<AuctionItemVo> records = new ArrayList<>();
        for (AuctionItem item : itemPage.getRecords()) {
            records.add(toVo(item, userId, userCache));
        }
        Page<AuctionItemVo> voPage = new Page<>(itemPage.getCurrent(), itemPage.getSize(), itemPage.getTotal());
        voPage.setRecords(records);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuctionItemVo detail(Long userId, Integer id) {
        doSettleExpired();
        AuctionItem item = getItemOrThrow(id);
        return toVo(item, userId, new HashMap<>());
    }

    @Override
    public Integer addAuction(Long userId, AuctionAddRequest request) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        checkMerchant(userId);
        if (StringUtils.isBlank(request.getGoodsName())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写商品名称");
        }
        if (StringUtils.isBlank(request.getGoodsImg())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传商品图片");
        }
        if (request.getGoodsName().trim().length() > 100) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品名称不能超过100个字符");
        }
        if (StringUtils.isNotBlank(request.getGoodsDesc()) && request.getGoodsDesc().trim().length() > 1000) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品描述不能超过1000个字符");
        }
        if (request.getStartPrice() == null || request.getStartPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "起拍价必须大于0");
        }
        if (request.getMinIncrement() == null || request.getMinIncrement().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "最低加价必须大于0");
        }
        if (request.getExpectedPrice() == null || request.getExpectedPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "预估价必须大于0");
        }
        if (request.getExpectedPrice().compareTo(request.getStartPrice()) < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "预估价不能低于起拍价");
        }
        if (request.getEndTime() == null || !request.getEndTime().after(new Date())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "截止时间必须晚于当前时间");
        }
        BigDecimal startPrice = request.getStartPrice().setScale(2, RoundingMode.HALF_UP);
        AuctionItem item = new AuctionItem();
        item.setMerchantId(userId);
        item.setGoodsName(request.getGoodsName().trim());
        item.setGoodsImg(request.getGoodsImg().trim());
        item.setGoodsDesc(StringUtils.trimToNull(request.getGoodsDesc()));
        item.setStartPrice(startPrice);
        item.setMinIncrement(request.getMinIncrement().setScale(2, RoundingMode.HALF_UP));
        item.setExpectedPrice(request.getExpectedPrice().setScale(2, RoundingMode.HALF_UP));
        item.setCurrentPrice(startPrice);
        item.setEndTime(request.getEndTime());
        item.setStatus(STATUS_ONGOING);
        item.setCreateTime(new Date());
        auctionItemMapper.insert(item);
        return item.getId();
    }

    @Override
    public List<AuctionBidVo> listBids(Long userId, Integer auctionId) {
        if (auctionId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "拍卖ID不能为空");
        }
        getItemOrThrow(auctionId);
        QueryWrapper<AuctionBid> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("auctionId", auctionId);
        queryWrapper.orderByDesc("id");
        List<AuctionBid> bids = auctionBidMapper.selectList(queryWrapper);
        Map<Long, User> userCache = new HashMap<>();
        List<AuctionBidVo> result = new ArrayList<>();
        for (AuctionBid bid : bids) {
            AuctionBidVo vo = new AuctionBidVo();
            BeanUtils.copyProperties(bid, vo);
            User bidder = getCachedUser(userCache, bid.getBidderId());
            if (bidder != null) {
                vo.setBidderName(bidder.getUsername());
                vo.setBidderAvatar(bidder.getAvatarUrl());
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean bid(Long userId, AuctionBidRequest request) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (request == null || request.getAuctionId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "拍卖ID不能为空");
        }
        if (request.getBidPrice() == null || request.getBidPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "出价金额必须大于0");
        }
        AuctionItem item = getItemOrThrow(request.getAuctionId());
        if (!STATUS_ONGOING.equals(item.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "拍卖已结束");
        }
        if (item.getEndTime() != null && !item.getEndTime().after(new Date())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "拍卖已截止");
        }
        if (Objects.equals(item.getMerchantId(), userId)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "不能对自己的拍卖出价");
        }
        BigDecimal bidPrice = request.getBidPrice().setScale(2, RoundingMode.HALF_UP);
        boolean hasBid = item.getHighestBidderId() != null;
        BigDecimal minBid = hasBid
                ? item.getCurrentPrice().add(item.getMinIncrement())
                : item.getStartPrice();
        if (bidPrice.compareTo(minBid) < 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                    "最低出价为 ¥" + minBid.stripTrailingZeros().toPlainString());
        }
        QueryWrapper<AuctionItem> updateWrapper = new QueryWrapper<>();
        updateWrapper.eq("id", item.getId());
        updateWrapper.eq("status", STATUS_ONGOING);
        if (hasBid) {
            updateWrapper.eq("currentPrice", item.getCurrentPrice());
            updateWrapper.eq("highestBidderId", item.getHighestBidderId());
        } else {
            updateWrapper.isNull("highestBidderId");
        }
        Date now = new Date();
        AuctionItem update = new AuctionItem();
        update.setCurrentPrice(bidPrice);
        update.setHighestBidderId(userId);
        update.setHighestBidTime(now);
        if (auctionItemMapper.update(update, updateWrapper) == 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "出价失败，当前价格已变化，请刷新后重试");
        }
        AuctionBid bid = new AuctionBid();
        bid.setAuctionId(item.getId());
        bid.setBidderId(userId);
        bid.setBidPrice(bidPrice);
        bid.setCreateTime(now);
        auctionBidMapper.insert(bid);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean closeEarly(Long userId, Integer auctionId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        if (auctionId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "拍卖ID不能为空");
        }
        AuctionItem item = getItemOrThrow(auctionId);
        if (!Objects.equals(item.getMerchantId(), userId)) {
            throw new BusinessException(ErrorCode.NO_AUTH, "只有发布商家可以提前截止拍卖");
        }
        if (!STATUS_ONGOING.equals(item.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "拍卖已结束");
        }
        if (item.getEndTime() != null && !item.getEndTime().after(new Date())) {
            settleAuctionInternal(auctionId);
            return true;
        }
        if (item.getHighestBidderId() == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "暂无出价，不能提前截止");
        }
        if (item.getCurrentPrice().compareTo(item.getExpectedPrice()) < 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "当前最高出价未达到预估价，不能提前截止");
        }
        settleAuctionInternal(auctionId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleExpiredAuctions() {
        doSettleExpired();
    }

    @Override
    public String uploadImage(Long userId, MultipartFile file) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        checkMerchant(userId);
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择图片");
        }
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传图片文件");
        }
        return imgUploadUtil.handleAuctionFileUpload(userId, file);
    }

    private void doSettleExpired() {
        QueryWrapper<AuctionItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", STATUS_ONGOING);
        queryWrapper.le("endTime", new Date());
        List<AuctionItem> expiredList = auctionItemMapper.selectList(queryWrapper);
        for (AuctionItem item : expiredList) {
            settleAuctionInternal(item.getId());
        }
    }

    private void settleAuctionInternal(Integer auctionId) {
        AuctionItem item = auctionItemMapper.selectById(auctionId);
        if (item == null || !STATUS_ONGOING.equals(item.getStatus())) {
            return;
        }
        Date now = new Date();
        QueryWrapper<AuctionItem> claimWrapper = new QueryWrapper<>();
        claimWrapper.eq("id", auctionId);
        claimWrapper.eq("status", STATUS_ONGOING);
        if (item.getHighestBidderId() == null) {
            AuctionItem update = new AuctionItem();
            update.setStatus(STATUS_UNSOLD);
            update.setSettleTime(now);
            auctionItemMapper.update(update, claimWrapper);
            return;
        }
        AuctionItem update = new AuctionItem();
        update.setStatus(STATUS_SOLD);
        update.setSettleTime(now);
        if (auctionItemMapper.update(update, claimWrapper) == 0) {
            return;
        }

        // 成交后生成一条隐藏商品记录供订单展示使用
        Goods goods = new Goods();
        goods.setMerchantId(item.getMerchantId());
        goods.setGoodsName(item.getGoodsName());
        goods.setGoodsImg(item.getGoodsImg());
        goods.setGoodsPrice(item.getCurrentPrice());
        goods.setSoldNum(0);
        goods.setRemainNum(0);
        goods.setGoodsTime(now);
        goods.setGoodsShelf(3650);
        goods.setGoodsDesc(item.getGoodsDesc());
        goods.setStatus(1);
        goods.setGoodsClass(6);
        goodsMapper.insert(goods);

        // 为最高出价人生成待付款订单
        Orders order = new Orders();
        order.setUserId(item.getHighestBidderId());
        order.setGoodsId(goods.getId());
        order.setOrderNum(1);
        order.setTotalPrice(item.getCurrentPrice());
        order.setAddress("拍卖成交，待与商家确认收货地址");
        order.setMerchantId(item.getMerchantId());
        order.setOrderTime(now);
        order.setOrderState("待付款");
        order.setRemark("拍卖成交：" + item.getGoodsName());
        ordersMapper.insert(order);

        AuctionItem updateIds = new AuctionItem();
        updateIds.setId(auctionId);
        updateIds.setGoodsId(goods.getId());
        updateIds.setOrderId(order.getId());
        auctionItemMapper.updateById(updateIds);
    }

    private AuctionItem getItemOrThrow(Integer id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "拍卖ID不能为空");
        }
        AuctionItem item = auctionItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "拍卖不存在");
        }
        return item;
    }

    private void checkMerchant(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !Objects.equals(user.getUserRole(), UserConstant.SHOP_ROLE)) {
            throw new BusinessException(ErrorCode.NO_AUTH, "只有商家可以发布拍卖");
        }
    }

    private AuctionItemVo toVo(AuctionItem item, Long userId, Map<Long, User> userCache) {
        AuctionItemVo vo = new AuctionItemVo();
        BeanUtils.copyProperties(item, vo);
        User merchant = getCachedUser(userCache, item.getMerchantId());
        if (merchant != null) {
            vo.setMerchantName(merchant.getUsername());
            vo.setMerchantAvatar(merchant.getAvatarUrl());
        }
        if (item.getHighestBidderId() != null) {
            User bidder = getCachedUser(userCache, item.getHighestBidderId());
            if (bidder != null) {
                vo.setHighestBidderName(bidder.getUsername());
                vo.setHighestBidderAvatar(bidder.getAvatarUrl());
            }
        }
        boolean isOwner = Objects.equals(item.getMerchantId(), userId);
        if (!isOwner) {
            vo.setExpectedPrice(null);
        }
        boolean canCloseEarly = isOwner
                && STATUS_ONGOING.equals(item.getStatus())
                && item.getHighestBidderId() != null
                && item.getCurrentPrice() != null
                && item.getExpectedPrice() != null
                && item.getCurrentPrice().compareTo(item.getExpectedPrice()) >= 0;
        vo.setCanCloseEarly(canCloseEarly);
        return vo;
    }

    private User getCachedUser(Map<Long, User> userCache, Long userId) {
        if (userId == null) {
            return null;
        }
        if (userCache.containsKey(userId)) {
            return userCache.get(userId);
        }
        User user = userMapper.selectById(userId);
        userCache.put(userId, user);
        return user;
    }
}
