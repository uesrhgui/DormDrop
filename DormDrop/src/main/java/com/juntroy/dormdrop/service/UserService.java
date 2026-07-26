package com.juntroy.dormdrop.service;

import com.juntroy.dormdrop.domain.User;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletRequest;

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
}
