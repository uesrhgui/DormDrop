package com.ruoyi.merchant.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.merchant.mapper.MerchantApplyMapper;
import com.ruoyi.merchant.domain.MerchantApply;
import com.ruoyi.merchant.service.IMerchantApplyService;

/**
 * 商家申请Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-11-15
 */
@Service
public class MerchantApplyServiceImpl implements IMerchantApplyService 
{
    @Autowired
    private MerchantApplyMapper merchantApplyMapper;

    /**
     * 查询商家申请
     * 
     * @param id 商家申请主键
     * @return 商家申请
     */
    @Override
    public MerchantApply selectMerchantApplyById(Long id)
    {
        return merchantApplyMapper.selectMerchantApplyById(id);
    }

    /**
     * 查询商家申请列表
     * 
     * @param merchantApply 商家申请
     * @return 商家申请
     */
    @Override
    public List<MerchantApply> selectMerchantApplyList(MerchantApply merchantApply)
    {
        return merchantApplyMapper.selectMerchantApplyList(merchantApply);
    }

    /**
     * 新增商家申请
     * 
     * @param merchantApply 商家申请
     * @return 结果
     */
    @Override
    public int insertMerchantApply(MerchantApply merchantApply)
    {
        return merchantApplyMapper.insertMerchantApply(merchantApply);
    }

    /**
     * 修改商家申请
     * 
     * @param merchantApply 商家申请
     * @return 结果
     */
    @Override
    public int updateMerchantApply(MerchantApply merchantApply)
    {
        return merchantApplyMapper.updateMerchantApply(merchantApply);
    }

    /**
     * 批量删除商家申请
     * 
     * @param ids 需要删除的商家申请主键
     * @return 结果
     */
    @Override
    public int deleteMerchantApplyByIds(Long[] ids)
    {
        return merchantApplyMapper.deleteMerchantApplyByIds(ids);
    }

    /**
     * 删除商家申请信息
     * 
     * @param id 商家申请主键
     * @return 结果
     */
    @Override
    public int deleteMerchantApplyById(Long id)
    {
        return merchantApplyMapper.deleteMerchantApplyById(id);
    }

    @Override
    public int reject(MerchantApply merchantApply) {
        Long id = merchantApply.getId();
        Long userId = merchantApply.getApplicantId();
        return merchantApplyMapper.reject(id, userId);
    }

    @Override
    public int passMerchantApply(MerchantApply merchantApply) {
        Long id = merchantApply.getId();
        return merchantApplyMapper.pass(id);
    }
}
