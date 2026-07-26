package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.contant.UserConstant;
import com.juntroy.dormdrop.domain.Merchantapply;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.service.MerchantapplyService;
import com.juntroy.dormdrop.mapper.MerchantapplyMapper;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author juntroy
* @description 针对表【merchantApply】的数据库操作Service实现
* @createDate 2025-11-15 14:35:14
*/
@Service
public class MerchantapplyServiceImpl extends ServiceImpl<MerchantapplyMapper, Merchantapply>
    implements MerchantapplyService{

    @Resource
    private MerchantapplyMapper merchantapplyMapper;
    @Resource
    private UserService userService;

    @Override
    public Boolean add(Long id) {
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("id", id);
        User user = userService.getOne(userQueryWrapper);
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户不存在");
        }
        if (user.getUserRole() == UserConstant.SHOP_ROLE){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户已经是商家");
        }
        QueryWrapper<Merchantapply> merchantapplyQueryWrapper = new QueryWrapper<>();
        merchantapplyQueryWrapper.eq("applicantId", id);
        merchantapplyQueryWrapper.eq("status", "待处理");
        List<Merchantapply> merchantability = merchantapplyMapper.selectList(merchantapplyQueryWrapper);
        if (!merchantability.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户已提交申请");
        }
        Merchantapply merchantapply = new Merchantapply();
        merchantapply.setApplicantId(id);
        return this.save(merchantapply);
    }

    @Override
    public List<Merchantapply> searchMerchantsByUserId(Long userId) {
        QueryWrapper<Merchantapply> merchantapplyQueryWrapper = new QueryWrapper<>();
        merchantapplyQueryWrapper.eq("applicantId", userId);
        //倒序
        merchantapplyQueryWrapper.orderByDesc("id");
        return merchantapplyMapper.selectList(merchantapplyQueryWrapper);
    }

    @Override
    public Boolean cancel(Integer id, Long userId) {
        QueryWrapper<Merchantapply> merchantapplyQueryWrapper = new QueryWrapper<>();
        merchantapplyQueryWrapper.eq("id", id);
        merchantapplyQueryWrapper.eq("applicantId", userId);
        merchantapplyQueryWrapper.eq("status", "待处理");
        long count = this.count(merchantapplyQueryWrapper);
        if (count == 0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申请不存在");
        }
        Merchantapply merchantapply = new Merchantapply();
        merchantapply.setId(id);
        merchantapply.setStatus("已取消");
        return this.update(merchantapply, merchantapplyQueryWrapper);
    }
}




