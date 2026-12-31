package com.juntroy.dormdrop.service;

import com.juntroy.dormdrop.request.vo.MerchantDetailVo;

/**
 * 商家详情Service
 *
 * @author JunTroy
 * @email 1437743263@qq.com
 */
public interface MerchantService {

    MerchantDetailVo detail(Long userId, Long merchantId);
}
