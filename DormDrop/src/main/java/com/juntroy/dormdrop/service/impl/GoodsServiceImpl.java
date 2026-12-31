package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.domain.Goodsclass;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.mapper.GoodsclassMapper;
import com.juntroy.dormdrop.mapper.UserMapper;
import com.juntroy.dormdrop.request.AdminGoodsListRequest;
import com.juntroy.dormdrop.request.GoodsSearchRequest;
import com.juntroy.dormdrop.request.UpdateGoodsRequest;
import com.juntroy.dormdrop.request.UpdateGoodsTimeRequest;
import com.juntroy.dormdrop.request.vo.GetGoodsVo;
import com.juntroy.dormdrop.service.GoodsService;
import com.juntroy.dormdrop.mapper.GoodsMapper;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
* @author juntroy
* @description 针对表【goods(商品表)】的数据库操作Service实现
* @createDate 2025-11-16 21:37:30
*/
@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods>
    implements GoodsService{

    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private GoodsclassMapper goodsclassMapper;
    @Resource
    private UserMapper userMapper;

    @Override
    public Page<Goods> search(GoodsSearchRequest goodsSearchRequest) {
        int pageNum = goodsSearchRequest.getPageNum();
        int pageSize = goodsSearchRequest.getPageSize();
        if (pageNum <= 0 || pageSize <= 0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数长度错误");
        }
        if (pageSize > 50){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求页面长度过长");
        }
        int goodsClass = goodsSearchRequest.getGoodsClass();
        Goodsclass byId = goodsclassMapper.selectById(goodsClass);
        if (byId == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品分类不存在");
        }
        QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
        goodsQueryWrapper.eq("goodsClass", goodsClass);
        goodsQueryWrapper.ne("status", 1);
        if (goodsSearchRequest.getGoodsName() != null){
            goodsQueryWrapper.like("goodsName", goodsSearchRequest.getGoodsName());
        }
        return this.page(new Page<>(pageNum, pageSize), goodsQueryWrapper);
    }

    @Override
    public List<Goods> myGoods(Long id, String goodsName) {
        QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
        goodsQueryWrapper.eq("merchantId", id);
        if (goodsName != null){
            goodsQueryWrapper.like("goodsName", goodsName);
        }
        return this.list(goodsQueryWrapper);
    }

    @Override
    public Boolean updateGoods(UpdateGoodsRequest updateRequest) {
        QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
        goodsQueryWrapper.eq("id", updateRequest.getId());

        Goods byId = this.getById(updateRequest.getId());
        if (byId == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }

        Integer status = updateRequest.getStatus();
        if (status != null) {
            if (status == 1 && byId.getStatus() == 0){
                return goodsMapper.clineGoods(updateRequest.getId());
            }
            byId.setStatus(status);
        }

        Boolean hasExpiry = updateRequest.getHasExpiry();
        if (Boolean.FALSE.equals(hasExpiry)) {
            byId.setGoodsTime(null);
            byId.setGoodsShelf(null);
        } else {
            boolean expiryChanged = false;
            Date goodsTime = updateRequest.getGoodsTime();
            if (goodsTime != null) {
                if (goodsTime.getTime() > System.currentTimeMillis()) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品生产时间错误");
                }
                byId.setGoodsTime(goodsTime);
                expiryChanged = true;
            }

            Integer goodsShelf = updateRequest.getGoodsShelf();
            if (goodsShelf != null) {
                if (goodsShelf <= 0) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品保质期错误");
                }
                byId.setGoodsShelf(goodsShelf);
                expiryChanged = true;
            }

            if (Boolean.TRUE.equals(hasExpiry)) {
                if (byId.getGoodsTime() == null || byId.getGoodsShelf() == null) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "请同时填写生产日期和保质期");
                }
                expiryChanged = true;
            }
            if (expiryChanged) {
                if ((byId.getGoodsTime() == null) != (byId.getGoodsShelf() == null)) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "生产日期和保质期需同时填写或同时不填");
                }
                if (byId.getGoodsTime() != null && byId.getGoodsShelf() != null
                        && isExpired(byId.getGoodsTime(), byId.getGoodsShelf())) {
                    throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品已过期");
                }
            }
        }

        String goodsDesc = updateRequest.getGoodsDesc();
        if (goodsDesc != null) {
            byId.setGoodsDesc(goodsDesc);
        }

        String exchangeNote = updateRequest.getExchangeNote();
        if (exchangeNote != null) {
            if (exchangeNote.trim().length() > 500) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "换物备注不能超过500个字符");
            }
            byId.setExchangeNote(exchangeNote.trim());
        }

        Integer remainNum = updateRequest.getRemainNum();
        if (remainNum != null) {
            if (remainNum <= 0){
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品剩余数量错误");
            }
            byId.setRemainNum(remainNum);
        }

        int update = goodsMapper.updateById(byId);
        if (byId.getGoodsTime() == null && byId.getGoodsShelf() == null) {
            UpdateWrapper<Goods> clearWrapper = new UpdateWrapper<>();
            clearWrapper.eq("id", byId.getId());
            clearWrapper.set("goodsTime", null);
            clearWrapper.set("goodsShelf", null);
            goodsMapper.update(null, clearWrapper);
        }
        return update > 0;
    }

    @Override
    public Boolean updateTime(UpdateGoodsTimeRequest updateRequest) {
        if (updateRequest == null || updateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }
        Goods byId = this.getById(updateRequest.getId());
        if (byId == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }
        if (Boolean.FALSE.equals(updateRequest.getHasExpiry())) {
            UpdateWrapper<Goods> clearWrapper = new UpdateWrapper<>();
            clearWrapper.eq("id", byId.getId());
            clearWrapper.set("goodsTime", null);
            clearWrapper.set("goodsShelf", null);
            return goodsMapper.update(null, clearWrapper) > 0;
        }
        if (updateRequest.getGoodsTime() == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品生产时间错误");
        }
        //如果日期大于今天
        if (updateRequest.getGoodsTime().getTime() > System.currentTimeMillis()){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品生产时间错误");
        }
        if (updateRequest.getGoodsShelf() == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品保质期错误");
        }
        if (updateRequest.getGoodsShelf() <= 0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品保质期错误");
        }
        if (isExpired(updateRequest.getGoodsTime(), updateRequest.getGoodsShelf())){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品已过期");
        }
        byId.setGoodsTime(updateRequest.getGoodsTime());
        byId.setGoodsShelf(updateRequest.getGoodsShelf());
        int update = goodsMapper.updateById(byId);
        return update > 0;
    }

    @Override
    public GetGoodsVo getGoodsById(Integer id) {
        Goods goods = goodsMapper.selectById(id);
        if (goods == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品不存在");
        }
        if (goods.getStatus() == 1){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品已下架");
        }
        Long merchantId = goods.getMerchantId();
        User user = userMapper.selectById(merchantId);
        GetGoodsVo getGoodsVo = new GetGoodsVo();
        getGoodsVo.setId(goods.getId());
        getGoodsVo.setMerchantId(merchantId);
        getGoodsVo.setMerchantScore(user.getScore());
        getGoodsVo.setMerchantName(user.getUsername());
        getGoodsVo.setMerchantImg(user.getAvatarUrl());
        getGoodsVo.setGoodsName(goods.getGoodsName());
        getGoodsVo.setGoodsImg(goods.getGoodsImg());
        getGoodsVo.setGoodsPrice(goods.getGoodsPrice());
        getGoodsVo.setSoldNum(goods.getSoldNum());
        getGoodsVo.setRemainNum(goods.getRemainNum());
        getGoodsVo.setGoodsTime(goods.getGoodsTime());
        getGoodsVo.setGoodsShelf(goods.getGoodsShelf());
        getGoodsVo.setGoodsDesc(goods.getGoodsDesc());
        getGoodsVo.setExchangeNote(goods.getExchangeNote());
        return getGoodsVo;
    }

    @Override
    public Page<Goods> adminList(AdminGoodsListRequest request) {
        int pageNum = request.getPageNum();
        int pageSize = request.getPageSize();
        if (pageNum <= 0 || pageSize <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数长度错误");
        }
        if (pageSize > 50) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求页面长度过长");
        }
        return this.page(new Page<>(pageNum, pageSize), buildAdminQueryWrapper(request));
    }

    @Override
    public List<Goods> adminListAll(AdminGoodsListRequest request) {
        return this.list(buildAdminQueryWrapper(request));
    }

    @Override
    public Boolean adminAdd(Goods goods) {
        if (goods == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        if (goods.getMerchantId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商家ID不能为空");
        }
        if (userMapper.selectById(goods.getMerchantId()) == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商家不存在");
        }
        if (StringUtils.isBlank(goods.getGoodsName())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品名称不能为空");
        }
        if (StringUtils.isBlank(goods.getGoodsImg())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品图片不能为空");
        }
        if (goods.getGoodsPrice() == null || goods.getGoodsPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品价格错误");
        }
        if (goods.getRemainNum() == null || goods.getRemainNum() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品剩余数量错误");
        }
        boolean hasTime = goods.getGoodsTime() != null;
        boolean hasShelf = goods.getGoodsShelf() != null;
        if (hasTime != hasShelf) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "生产日期和保质期需同时填写或同时不填");
        }
        if (hasShelf && goods.getGoodsShelf() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品保质期错误");
        }
        if (hasTime && goods.getGoodsTime().getTime() > System.currentTimeMillis()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品生产时间不能晚于当前时间");
        }
        if (goods.getGoodsClass() == null || goodsclassMapper.selectById(goods.getGoodsClass()) == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品分类不存在");
        }
        if (goods.getExchangeNote() != null && goods.getExchangeNote().trim().length() > 500) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "换物备注不能超过500个字符");
        }
        goods.setId(null);
        if (goods.getSoldNum() == null) {
            goods.setSoldNum(0);
        }
        if (goods.getStatus() == null) {
            goods.setStatus(0);
        }
        return this.save(goods);
    }

    @Override
    public Boolean adminUpdate(Goods goods) {
        if (goods == null || goods.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        }
        Goods oldGoods = this.getById(goods.getId());
        if (oldGoods == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }
        if (goods.getMerchantId() != null && userMapper.selectById(goods.getMerchantId()) == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商家不存在");
        }
        if (goods.getGoodsPrice() != null && goods.getGoodsPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品价格错误");
        }
        if (goods.getRemainNum() != null && goods.getRemainNum() < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品剩余数量错误");
        }
        if (goods.getSoldNum() != null && goods.getSoldNum() < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品已售数错误");
        }
        boolean hasTime = goods.getGoodsTime() != null;
        boolean hasShelf = goods.getGoodsShelf() != null;
        if (hasTime != hasShelf) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "生产日期和保质期需同时填写或同时不填");
        }
        if (hasShelf && goods.getGoodsShelf() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品保质期错误");
        }
        if (hasTime && goods.getGoodsTime().getTime() > System.currentTimeMillis()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品生产时间不能晚于当前时间");
        }
        if (goods.getGoodsClass() != null && goodsclassMapper.selectById(goods.getGoodsClass()) == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品分类不存在");
        }
        if (goods.getExchangeNote() != null && goods.getExchangeNote().trim().length() > 500) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "换物备注不能超过500个字符");
        }
        int update = goodsMapper.updateById(goods);
        if (goods.getGoodsTime() == null && goods.getGoodsShelf() == null) {
            UpdateWrapper<Goods> clearWrapper = new UpdateWrapper<>();
            clearWrapper.eq("id", goods.getId());
            clearWrapper.set("goodsTime", null);
            clearWrapper.set("goodsShelf", null);
            goodsMapper.update(null, clearWrapper);
        }
        return update > 0;
    }

    @Override
    public Boolean adminDelete(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择要删除的商品");
        }
        return this.removeByIds(ids);
    }

    private QueryWrapper<Goods> buildAdminQueryWrapper(AdminGoodsListRequest request) {
        QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
        if (request == null) {
            return goodsQueryWrapper;
        }
        if (request.getMerchantId() != null) {
            goodsQueryWrapper.eq("merchantId", request.getMerchantId());
        }
        if (StringUtils.isNotBlank(request.getGoodsName())) {
            goodsQueryWrapper.like("goodsName", request.getGoodsName());
        }
        if (request.getGoodsClass() != null) {
            goodsQueryWrapper.eq("goodsClass", request.getGoodsClass());
        }
        if (request.getStatus() != null) {
            goodsQueryWrapper.eq("status", request.getStatus());
        }
        goodsQueryWrapper.orderByDesc("id");
        return goodsQueryWrapper;
    }

    /**
     * 判断商品是否已过期
     *
     * @param createDate 创建时间
     * @param expireDays 过期天数
     * @return 是否已过期
     */
    private boolean isExpired(Date createDate, long expireDays) {
        // 避免调用 toInstant()，改用 getTime() 获取毫秒数
        long createTime = createDate.getTime();
        long now = System.currentTimeMillis();
        long expireMillis = TimeUnit.DAYS.toMillis(expireDays);

        // 逻辑：当前时间 - 创建时间 > 过期毫秒数 → 过期
        return (now - createTime) > expireMillis;
    }
}




