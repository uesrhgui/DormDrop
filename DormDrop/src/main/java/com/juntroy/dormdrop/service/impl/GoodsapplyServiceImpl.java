package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.domain.Goods;
import com.juntroy.dormdrop.domain.Goodsapply;
import com.juntroy.dormdrop.domain.Goodsclass;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.mapper.GoodsMapper;
import com.juntroy.dormdrop.request.AdminGoodsapplyListRequest;
import com.juntroy.dormdrop.request.GoodsAddRequest;
import com.juntroy.dormdrop.request.vo.AdminGoodsapplyVo;
import com.juntroy.dormdrop.service.GoodsapplyService;
import com.juntroy.dormdrop.mapper.GoodsapplyMapper;
import com.juntroy.dormdrop.service.GoodsclassService;
import com.juntroy.dormdrop.util.imgUploadUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.juntroy.dormdrop.util.imgUploadUtil.deleteImg;

/**
 * @author juntroy
 * @description 针对表【goodsApply】的数据库操作Service实现
 * @createDate 2025-11-15 15:16:20
 */
@Service
public class GoodsapplyServiceImpl extends ServiceImpl<GoodsapplyMapper, Goodsapply>
        implements GoodsapplyService {
    @Resource
    private GoodsapplyMapper goodsapplyMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private GoodsclassService goodsclassService;

    @Override
    public Boolean addGoods(Long userId, GoodsAddRequest goodsAddRequest) {

        Boolean hasExpiry = goodsAddRequest.getHasExpiry();
        if (hasExpiry == null) {
            hasExpiry = goodsAddRequest.getGoodsTime() != null || goodsAddRequest.getGoodsShelf() != null;
        }
        if (hasExpiry) {
            if (goodsAddRequest.getGoodsTime() == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择生产日期");
            } else if (goodsAddRequest.getGoodsTime().getTime() > System.currentTimeMillis()) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品生产时间不能晚于当前时间");
            }
            if (goodsAddRequest.getGoodsShelf() == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写商品保质期");
            }
            if (goodsAddRequest.getGoodsShelf() <= 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品保质期错误");
            }
            if (isExpired(goodsAddRequest.getGoodsTime(), goodsAddRequest.getGoodsShelf())){
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品保质期错误");
            }
        }
        if (goodsAddRequest.getGoodsName() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写商品名称");
        }
        if (goodsAddRequest.getGoodsPrice() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写商品价格");
        }
        if (goodsAddRequest.getGoodsNum() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写商品数量");
        }
        if (goodsAddRequest.getGoodsClass() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择商品类型");
        }
        if (goodsAddRequest.getGoodsImg() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传商品图片");
        }
        if (goodsAddRequest.getGoodsDesc() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写商品说明");
        }
        if (goodsAddRequest.getExchangeNote() != null && goodsAddRequest.getExchangeNote().trim().length() > 500) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "换物备注不能超过500个字符");
        }
        Integer goodsClass = goodsAddRequest.getGoodsClass();
        Goodsclass byId = goodsclassService.getById(goodsClass);
        if (byId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品分类不存在");
        }

        QueryWrapper<Goodsapply> goodsapplyQueryWrapper = new QueryWrapper<>();
        goodsapplyQueryWrapper.eq("applicantId", userId);
        goodsapplyQueryWrapper.eq("status", "待处理");
        goodsapplyQueryWrapper.eq("goodsName", goodsAddRequest.getGoodsName());
        if (this.count(goodsapplyQueryWrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "相同商品请勿重复申请");
        }
        Goodsapply goodsapply = new Goodsapply();
        goodsapply.setApplicantId(userId);
        goodsapply.setGoodsName(goodsAddRequest.getGoodsName());
        goodsapply.setGoodsPrice(goodsAddRequest.getGoodsPrice());
        goodsapply.setGoodsNum(goodsAddRequest.getGoodsNum());
        goodsapply.setGoodsTime(hasExpiry ? goodsAddRequest.getGoodsTime() : null);
        goodsapply.setGoodsShelf(hasExpiry ? goodsAddRequest.getGoodsShelf() : null);
        goodsapply.setGoodsDesc(goodsAddRequest.getGoodsDesc());
        goodsapply.setExchangeNote(StringUtils.trimToNull(goodsAddRequest.getExchangeNote()));
        goodsapply.setGoodsImg(goodsAddRequest.getGoodsImg());
        goodsapply.setGoodsClass(goodsAddRequest.getGoodsClass());
        return this.save(goodsapply);
    }

    @Override
    public Boolean addGoodsImg(Long id, MultipartFile file) {
        //获取文件名
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传文件");
        }
        QueryWrapper<Goodsapply> goodsapplyQueryWrapper = new QueryWrapper<>();
        goodsapplyQueryWrapper.eq("applicantId", id);
        goodsapplyQueryWrapper.eq("goodsImg", fileName);
        Goodsapply goodsapply = this.getOne(goodsapplyQueryWrapper);
        int count = 0;
        while (goodsapply == null) {
            try {
                Thread.sleep(500);
                count++;
                if (count > 10) {
                    throw new BusinessException(ErrorCode.SYSTEM_ERROR, "请求超时，请重新提交");
                }
            } catch (InterruptedException e) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "系统错误");
            }
            goodsapply = this.getOne(goodsapplyQueryWrapper);
        }
        String imgUrl = imgUploadUtil.handleFileUpload(id, file);
        goodsapply.setApplicantId(id);
        goodsapply.setGoodsImg(imgUrl);
        return goodsapplyMapper.updateById(goodsapply) > 0;
    }

    @Override
    public List<Goodsapply> searchGoodsByUserId(Long userId, String status) {
        QueryWrapper<Goodsapply> goodsapplyQueryWrapper = new QueryWrapper<>();
        goodsapplyQueryWrapper.eq("applicantId", userId);
        if (status != null) {
            goodsapplyQueryWrapper.eq("status", status);
        }
        return this.list(goodsapplyQueryWrapper);
    }

    @Override
    public Boolean cancel(Integer id, Long userId) {
        QueryWrapper<Goodsapply> goodsapplyQueryWrapper = new QueryWrapper<>();
        goodsapplyQueryWrapper.eq("id", id);
        goodsapplyQueryWrapper.eq("applicantId", userId);
        goodsapplyQueryWrapper.eq("status", "待处理");
        long count = this.count(goodsapplyQueryWrapper);
        if (count == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "未找到该申请");
        }
        Goodsapply goodsapply = new Goodsapply();
        goodsapply.setId(id);
        goodsapply.setStatus("已取消");
        goodsapply.setGoodsImg("/upload/已删除.jpg");

        Goodsapply apply = this.getById(id);
        String goodsImg = apply.getGoodsImg();
        //取“/” 后面的全部
        String[] split = goodsImg.split("/");
        String imgName = split[split.length - 1];
        String applicantId = apply.getApplicantId().toString();
        deleteImg(applicantId + "/" + imgName);

        return this.updateById(goodsapply);
    }

    @Override
    public Page<AdminGoodsapplyVo> adminList(AdminGoodsapplyListRequest request) {
        int pageNum = request.getPageNum();
        int pageSize = request.getPageSize();
        if (pageNum <= 0 || pageSize <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数长度错误");
        }
        if (pageSize > 50) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求页面长度过长");
        }
        Page<Goodsapply> applyPage = this.page(new Page<>(pageNum, pageSize), buildAdminQueryWrapper(request));
        Page<AdminGoodsapplyVo> voPage = new Page<>(applyPage.getCurrent(), applyPage.getSize(), applyPage.getTotal());
        voPage.setRecords(toVoList(applyPage.getRecords()));
        return voPage;
    }

    @Override
    public List<AdminGoodsapplyVo> adminListAll(AdminGoodsapplyListRequest request) {
        return toVoList(this.list(buildAdminQueryWrapper(request)));
    }

    @Override
    public AdminGoodsapplyVo adminDetail(Integer id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申请ID不能为空");
        }
        Goodsapply apply = this.getById(id);
        if (apply == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "申请不存在");
        }
        AdminGoodsapplyVo vo = new AdminGoodsapplyVo();
        BeanUtils.copyProperties(apply, vo);
        Goodsclass goodsclass = goodsclassService.getById(apply.getGoodsClass());
        if (goodsclass != null) {
            vo.setGoodsType(goodsclass.getName());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean pass(Integer id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申请ID不能为空");
        }
        Goodsapply apply = this.getById(id);
        if (apply == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "申请不存在");
        }
        if (!"待处理".equals(apply.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该申请已处理");
        }
        QueryWrapper<Goodsapply> wrapper = new QueryWrapper<>();
        wrapper.eq("id", id);
        wrapper.eq("status", "待处理");
        Goodsapply updateApply = new Goodsapply();
        updateApply.setStatus("申请通过");
        updateApply.setHandleTime(new Date());
        if (!this.update(updateApply, wrapper)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该申请已处理");
        }
        Goods goods = new Goods();
        goods.setMerchantId(apply.getApplicantId());
        goods.setGoodsName(apply.getGoodsName());
        goods.setGoodsImg(apply.getGoodsImg());
        goods.setGoodsPrice(apply.getGoodsPrice());
        goods.setSoldNum(0);
        goods.setRemainNum(apply.getGoodsNum());
        goods.setGoodsTime(apply.getGoodsTime());
        goods.setGoodsShelf(apply.getGoodsShelf());
        goods.setGoodsDesc(apply.getGoodsDesc());
        goods.setExchangeNote(apply.getExchangeNote());
        goods.setGoodsClass(apply.getGoodsClass());
        goods.setStatus(0);
        return goodsMapper.insert(goods) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reject(Integer id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申请ID不能为空");
        }
        Goodsapply apply = this.getById(id);
        if (apply == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "申请不存在");
        }
        if (!"待处理".equals(apply.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该申请已处理");
        }
        QueryWrapper<Goodsapply> wrapper = new QueryWrapper<>();
        wrapper.eq("id", id);
        wrapper.eq("status", "待处理");
        Goodsapply updateApply = new Goodsapply();
        updateApply.setStatus("申请驳回");
        updateApply.setHandleTime(new Date());
        updateApply.setGoodsImg("/upload/已删除.jpg");
        if (!this.update(updateApply, wrapper)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该申请已处理");
        }
        String goodsImg = apply.getGoodsImg();
        if (StringUtils.isNotBlank(goodsImg) && goodsImg.contains("/")) {
            String imgName = goodsImg.substring(goodsImg.lastIndexOf("/") + 1);
            if (!"已删除.jpg".equals(imgName)) {
                deleteImg(apply.getApplicantId() + "/" + imgName);
            }
        }
        return true;
    }

    private QueryWrapper<Goodsapply> buildAdminQueryWrapper(AdminGoodsapplyListRequest request) {
        QueryWrapper<Goodsapply> queryWrapper = new QueryWrapper<>();
        if (request == null) {
            return queryWrapper;
        }
        if (request.getApplicantId() != null) {
            queryWrapper.eq("applicantId", request.getApplicantId());
        }
        if (StringUtils.isNotBlank(request.getStatus())) {
            queryWrapper.eq("status", request.getStatus());
        }
        if (StringUtils.isNotBlank(request.getGoodsName())) {
            queryWrapper.like("goodsName", request.getGoodsName());
        }
        queryWrapper.orderByDesc("id");
        return queryWrapper;
    }

    private List<AdminGoodsapplyVo> toVoList(List<Goodsapply> applyList) {
        Map<Integer, String> classMap = new HashMap<>();
        for (Goodsclass goodsclass : goodsclassService.list()) {
            classMap.put(goodsclass.getId(), goodsclass.getName());
        }
        List<AdminGoodsapplyVo> voList = new ArrayList<>();
        for (Goodsapply apply : applyList) {
            AdminGoodsapplyVo vo = new AdminGoodsapplyVo();
            BeanUtils.copyProperties(apply, vo);
            vo.setGoodsType(classMap.get(apply.getGoodsClass()));
            voList.add(vo);
        }
        return voList;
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




