package com.juntroy.dormdrop.common.contant;

/**
 * Created by Juntroy on 2022/3/27
 * 用户常量
 */
public interface UserConstant {
    /**
     * 用户登录状态常量，用于标识用户登录状态的键名
     */
    String USER_LOGIN_STATE = "userLoginState";

    /**
     * 默认权限
     */
    int DEFAULT_ROLE = 1;

    /**
     * 管理员角色常量，用于标识管理员角色的权限等级
     */
    int ADMIN_ROLE = 0;

    /**
     * 商家角色常量，用于标识商家角色的权限等级
     */
    int SHOP_ROLE = 2;

}
