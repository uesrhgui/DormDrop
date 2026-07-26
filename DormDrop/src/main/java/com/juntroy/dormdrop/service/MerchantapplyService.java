package com.juntroy.dormdrop.service;

import com.juntroy.dormdrop.domain.Merchantapply;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author juntroy
* @description 针对表【merchantApply】的数据库操作Service
* @createDate 2025-11-15 14:35:14
*/
public interface MerchantapplyService extends IService<Merchantapply> {

    Boolean add(Long id);

    List<Merchantapply> searchMerchantsByUserId(Long userId);

    Boolean cancel(Integer id, Long userId);
}
