package com.ruoyi.goodsapply.service;

import java.util.List;
import com.ruoyi.goodsapply.domain.GoodsApply;

/**
 * 商品申请Service接口
 * 
 * @author ruoyi
 * @date 2025-11-16
 */
public interface IGoodsApplyService 
{
    /**
     * 查询商品申请
     * 
     * @param id 商品申请主键
     * @return 商品申请
     */
    public GoodsApply selectGoodsApplyById(Long id);

    /**
     * 查询商品申请列表
     * 
     * @param goodsApply 商品申请
     * @return 商品申请集合
     */
    public List<GoodsApply> selectGoodsApplyList(GoodsApply goodsApply);

    /**
     * 新增商品申请
     * 
     * @param goodsApply 商品申请
     * @return 结果
     */
    public int insertGoodsApply(GoodsApply goodsApply);

    /**
     * 修改商品申请
     * 
     * @param goodsApply 商品申请
     * @return 结果
     */
    public int updateGoodsApply(GoodsApply goodsApply);

    /**
     * 批量删除商品申请
     * 
     * @param ids 需要删除的商品申请主键集合
     * @return 结果
     */
    public int deleteGoodsApplyByIds(Long[] ids);

    /**
     * 删除商品申请信息
     * 
     * @param id 商品申请主键
     * @return 结果
     */
    public int deleteGoodsApplyById(Long id);

    int passMerchantApply(GoodsApply goodsApply);

    int reject(GoodsApply goodsApply);
}
