package com.juntroy.dormdrop.request;

import lombok.Data;

/**
 * 用户注册请求参数
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class UserRegisterRequest {
    /**
     * 用户账号
     */
    private String userAccount;

    /**
     * 用户密码
     */
    private String userPassword;

    /**
     * 确认密码
     */
    private String checkPassword;

    /**
     * 唯一编号
     */
    private String planetCode;
}

