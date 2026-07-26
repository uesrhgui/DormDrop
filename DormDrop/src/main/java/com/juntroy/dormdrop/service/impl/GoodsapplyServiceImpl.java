package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.domain.Goodsapply;
import com.juntroy.dormdrop.domain.Goodsclass;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.GoodsAddRequest;
import com.juntroy.dormdrop.service.GoodsapplyService;
import com.juntroy.dormdrop.mapper.GoodsapplyMapper;
import com.juntroy.dormdrop.service.GoodsclassService;
import com.juntroy.dormdrop.util.imgUploadUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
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
    private GoodsclassService goodsclassService;

    @Override
    public Boolean addGoods(Long userId, GoodsAddRequest goodsAddRequest) {

        if (goodsAddRequest.getGoodsTime() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择上新时间");
        } else if (goodsAddRequest.getGoodsTime().getTime() > System.currentTimeMillis()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "上新时间不能早于当前时间");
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
        if (goodsAddRequest.getGoodsShelf() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请填写商品保质期");
        }
        if (isExpired(goodsAddRequest.getGoodsTime(), goodsAddRequest.getGoodsShelf())){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品保质期错误");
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
        goodsapply.setGoodsTime(goodsAddRequest.getGoodsTime());
        goodsapply.setGoodsShelf(goodsAddRequest.getGoodsShelf());
        goodsapply.setGoodsDesc(goodsAddRequest.getGoodsDesc());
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
        goodsapply.setGoodsImg("http://localhost:80/upload/已删除.jpg");

        Goodsapply apply = this.getById(id);
        String goodsImg = apply.getGoodsImg();
        //取“/” 后面的全部
        String[] split = goodsImg.split("/");
        String imgName = split[split.length - 1];
        String applicantId = apply.getApplicantId().toString();
        deleteImg(applicantId + "/" + imgName);

        return this.updateById(goodsapply);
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




