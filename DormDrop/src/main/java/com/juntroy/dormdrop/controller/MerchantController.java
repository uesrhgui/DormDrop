package com.juntroy.dormdrop.controller;

import com.juntroy.dormdrop.common.BaseResponse;
import com.juntroy.dormdrop.common.ErrorCode;
import com.juntroy.dormdrop.common.ResultUtils;
import com.juntroy.dormdrop.domain.User;
import com.juntroy.dormdrop.exception.BusinessException;
import com.juntroy.dormdrop.request.vo.MerchantDetailVo;
import com.juntroy.dormdrop.service.MerchantService;
import com.juntroy.dormdrop.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商家详情Controller
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@RestController
@RequestMapping("/merchant")
public class MerchantController {

    @Resource
    private MerchantService merchantService;
    @Resource
    private UserService userService;

    /**
     * 获取商家详情及在售商品
     */
    @GetMapping("/detail")
    public BaseResponse<MerchantDetailVo> detail(@RequestParam("id") Long id, HttpServletRequest httpRequest) {
        User loginUser = userService.getLoginUser(httpRequest);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }
        return ResultUtils.success(merchantService.detail(loginUser.getId(), id));
    }
}
