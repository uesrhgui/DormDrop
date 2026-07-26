package com.ruoyi.goodsapply.service.impl;

import java.util.List;

import com.ruoyi.goods.service.IGoodsService;
import com.ruoyi.util.imgUpdateByDisk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.goodsapply.mapper.GoodsApplyMapper;
import com.ruoyi.goodsapply.domain.GoodsApply;
import com.ruoyi.goodsapply.service.IGoodsApplyService;

/**
 * 商品申请Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-11-16
 */
@Service
public class GoodsApplyServiceImpl implements IGoodsApplyService 
{
    @Autowired
    private GoodsApplyMapper goodsApplyMapper;
    /**
     * 查询商品申请
     * 
     * @param id 商品申请主键
     * @return 商品申请
     */
    @Override
    public GoodsApply selectGoodsApplyById(Long id)
    {
        return goodsApplyMapper.selectGoodsApplyById(id);
    }

    /**
     * 查询商品申请列表
     * 
     * @param goodsApply 商品申请
     * @return 商品申请
     */
    @Override
    public List<GoodsApply> selectGoodsApplyList(GoodsApply goodsApply)
    {
        return goodsApplyMapper.selectGoodsApplyList(goodsApply);
    }

    /**
     * 新增商品申请
     * 
     * @param goodsApply 商品申请
     * @return 结果
     */
    @Override
    public int insertGoodsApply(GoodsApply goodsApply)
    {
        return goodsApplyMapper.insertGoodsApply(goodsApply);
    }

    /**
     * 修改商品申请
     * 
     * @param goodsApply 商品申请
     * @return 结果
     */
    @Override
    public int updateGoodsApply(GoodsApply goodsApply)
    {
        return goodsApplyMapper.updateGoodsApply(goodsApply);
    }

    /**
     * 批量删除商品申请
     * 
     * @param ids 需要删除的商品申请主键
     * @return 结果
     */
    @Override
    public int deleteGoodsApplyByIds(Long[] ids)
    {
        return goodsApplyMapper.deleteGoodsApplyByIds(ids);
    }

    /**
     * 删除商品申请信息
     * 
     * @param id 商品申请主键
     * @return 结果
     */
    @Override
    public int deleteGoodsApplyById(Long id)
    {
        return goodsApplyMapper.deleteGoodsApplyById(id);
    }

    @Override
    public int passMerchantApply(GoodsApply goodsApply) {
        Long id = goodsApply.getId();
        return goodsApplyMapper.pass(id);
    }

    @Override
    public int reject(GoodsApply goodsApply) {
        Long id = goodsApply.getId();
        GoodsApply apply = goodsApplyMapper.selectGoodsApplyById(id);
        String goodsImg = apply.getGoodsImg();
        //取“/” 后面的全部
        String[] split = goodsImg.split("/");
        String imgName = split[split.length-1];
        String applicantId = apply.getApplicantId().toString();
        imgUpdateByDisk.deleteImg(applicantId+"/"+imgName);
        return goodsApplyMapper.reject(id);
    }
}
