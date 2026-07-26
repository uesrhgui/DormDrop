package com.juntroy.dormdrop.request;

import lombok.Data;

/**
 * 用户注册请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class UserLoginRequest {
    /**
     * 用户账号
     */
    private String userAccount;

    /**
     * 用户密码
     */
    private String userPassword;
}

