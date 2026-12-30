package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.contant.UserConstant;
import com.juntroy.dormdrop.domain.Merchantapply;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.AdminMerchantapplyListRequest;
import com.juntroy.dormdrop.service.MerchantapplyService;
import com.juntroy.dormdrop.mapper.MerchantapplyMapper;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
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

    @Override
    public Page<Merchantapply> adminList(AdminMerchantapplyListRequest request) {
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
    public List<Merchantapply> adminListAll(AdminMerchantapplyListRequest request) {
        return this.list(buildAdminQueryWrapper(request));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean pass(Integer id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申请ID不能为空");
        }
        Merchantapply apply = this.getById(id);
        if (apply == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "申请不存在");
        }
        if (!"待处理".equals(apply.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该申请已处理");
        }
        User user = userService.getById(apply.getApplicantId());
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "申请用户不存在");
        }
        updateHandleStatus(id, "申请通过");
        User updateUser = new User();
        updateUser.setId(user.getId());
        updateUser.setUserRole(UserConstant.SHOP_ROLE);
        return userService.updateById(updateUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reject(Integer id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申请ID不能为空");
        }
        Merchantapply apply = this.getById(id);
        if (apply == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "申请不存在");
        }
        if (!"待处理".equals(apply.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该申请已处理");
        }
        return updateHandleStatus(id, "申请驳回");
    }

    private Boolean updateHandleStatus(Integer id, String status) {
        QueryWrapper<Merchantapply> wrapper = new QueryWrapper<>();
        wrapper.eq("id", id);
        wrapper.eq("status", "待处理");
        Merchantapply updateApply = new Merchantapply();
        updateApply.setStatus(status);
        updateApply.setHandleTime(new Date());
        if (!this.update(updateApply, wrapper)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该申请已处理");
        }
        return true;
    }

    private QueryWrapper<Merchantapply> buildAdminQueryWrapper(AdminMerchantapplyListRequest request) {
        QueryWrapper<Merchantapply> queryWrapper = new QueryWrapper<>();
        if (request == null) {
            return queryWrapper;
        }
        if (request.getApplicantId() != null) {
            queryWrapper.eq("applicantId", request.getApplicantId());
        }
        if (StringUtils.isNotBlank(request.getStatus())) {
            queryWrapper.eq("status", request.getStatus());
        }
        queryWrapper.orderByDesc("id");
        return queryWrapper;
    }
}




