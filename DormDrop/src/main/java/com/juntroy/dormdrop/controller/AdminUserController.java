package com.juntroy.dormdrop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.common.contant.UserConstant;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.AdminUserListRequest;
import com.juntroy.dormdrop.service.UserService;
import com.juntroy.dormdrop.util.ExcelUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 后台客户管理Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/admin/user")
public class AdminUserController {

    @Resource
    private UserService userService;

    /**
     * 分页查询客户列表
     */
    @PostMapping("/list")
    public BaseResponse<Page<User>> list(@RequestBody AdminUserListRequest request, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        return ResultUtils.success(userService.adminList(request));
    }

    /**
     * 获取客户详情
     */
    @GetMapping("/detail")
    public BaseResponse<User> detail(Long id, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        return ResultUtils.success(userService.adminDetail(id));
    }

    /**
     * 新增客户
     */
    @PostMapping("/add")
    public BaseResponse<Boolean> add(@RequestBody User user, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        return ResultUtils.success(userService.adminAdd(user));
    }

    /**
     * 修改客户
     */
    @PostMapping("/update")
    public BaseResponse<Boolean> update(@RequestBody User user, HttpServletRequest httpRequest) {
        userService.getAdminUser(httpRequest);
        return ResultUtils.success(userService.adminUpdate(user));
    }

    /**
     * 批量删除客户
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> delete(@RequestBody List<Long> ids, HttpServletRequest httpRequest) {
        User adminUser = userService.getAdminUser(httpRequest);
        return ResultUtils.success(userService.adminDelete(ids, adminUser.getId()));
    }

    /**
     * 导出客户列表
     */
    @PostMapping("/export")
    public void export(@RequestBody AdminUserListRequest request, HttpServletRequest httpRequest,
                       HttpServletResponse response) {
        userService.getAdminUser(httpRequest);
        List<User> userList = userService.adminListAll(request);
        List<String> headers = Arrays.asList("用户ID", "用户昵称", "账号", "用户头像", "性别", "电话",
                "评分", "用户状态", "用户角色", "学号", "标签列表", "创建时间", "修改时间");
        List<List<Object>> rows = new ArrayList<>();
        for (User user : userList) {
            List<Object> row = new ArrayList<>();
            row.add(user.getId());
            row.add(user.getUsername());
            row.add(user.getUserAccount());
            row.add(user.getAvatarUrl());
            row.add(getGenderText(user.getGender()));
            row.add(user.getPhone());
            row.add(user.getScore());
            row.add(user.getUserStatus() != null && user.getUserStatus() == 0 ? "正常" : "禁用");
            row.add(getRoleText(user.getUserRole()));
            row.add(user.getAcademicNumber());
            row.add(user.getTags());
            row.add(user.getCreateTime());
            row.add(user.getUpdateTime());
            rows.add(row);
        }
        ExcelUtil.export(response, "客户数据", "客户", headers, rows);
    }

    private String getGenderText(Integer gender) {
        if (gender == null) {
            return "未知";
        }
        if (gender == 0) {
            return "男";
        }
        if (gender == 1) {
            return "女";
        }
        return "未知";
    }

    private String getRoleText(Integer userRole) {
        if (userRole == null) {
            return "";
        }
        if (userRole == UserConstant.ADMIN_ROLE) {
            return "管理员";
        }
        if (userRole == UserConstant.SHOP_ROLE) {
            return "商家";
        }
        return "普通用户";
    }
}
