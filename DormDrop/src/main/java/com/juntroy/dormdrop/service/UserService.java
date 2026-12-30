package com.juntroy.dormdrop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.domain.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.juntroy.dormdrop.request.AdminUserListRequest;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
* @author juntroy
* @description 针对表【user】的数据库操作Service
* @createDate 2025-11-04 19:51:42
*/
public interface UserService extends IService<User> {

    long userRegister(String userAccount, String userPassword, String checkPassword, String planetCode);

    User userLogin(String userAccount, String userPassword, HttpServletRequest request);

    User getSafetyUser(User user);

    boolean isAdmin(HttpServletRequest request);

    int userLogout(HttpServletRequest request);

    User getLoginUser(HttpServletRequest request);

    Integer updateUser(User user);

    Integer updatePassword(User loginUser, String oldPassword, String newPassword);

    /**
     * 获取当前登录管理员
     *
     * @param request 请求对象
     * @return 管理员用户
     */
    User getAdminUser(HttpServletRequest request);

    Page<User> adminList(AdminUserListRequest request);

    List<User> adminListAll(AdminUserListRequest request);

    User adminDetail(Long id);

    Boolean adminAdd(User user);

    Boolean adminUpdate(User user);

    Boolean adminDelete(List<Long> ids, Long currentAdminId);
}
