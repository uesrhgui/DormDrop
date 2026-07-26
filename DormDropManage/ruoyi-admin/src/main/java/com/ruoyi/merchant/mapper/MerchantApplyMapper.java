package com.ruoyi.merchant.mapper;

import java.util.List;
import com.ruoyi.merchant.domain.MerchantApply;

/**
 * 商家申请Mapper接口
 * 
 * @author ruoyi
 * @date 2025-11-15
 */
public interface MerchantApplyMapper 
{
    /**
     * 查询商家申请
     * 
     * @param id 商家申请主键
     * @return 商家申请
     */
    public MerchantApply selectMerchantApplyById(Long id);

    /**
     * 查询商家申请列表
     * 
     * @param merchantApply 商家申请
     * @return 商家申请集合
     */
    public List<MerchantApply> selectMerchantApplyList(MerchantApply merchantApply);

    /**
     * 新增商家申请
     * 
     * @param merchantApply 商家申请
     * @return 结果
     */
    public int insertMerchantApply(MerchantApply merchantApply);

    /**
     * 修改商家申请
     * 
     * @param merchantApply 商家申请
     * @return 结果
     */
    public int updateMerchantApply(MerchantApply merchantApply);

    /**
     * 删除商家申请
     * 
     * @param id 商家申请主键
     * @return 结果
     */
    public int deleteMerchantApplyById(Long id);

    /**
     * 批量删除商家申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMerchantApplyByIds(Long[] ids);

    int reject(Long id, Long applicantId);

    int pass(Long id);
}
