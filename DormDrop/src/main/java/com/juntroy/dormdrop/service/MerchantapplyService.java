package com.juntroy.dormdrop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.juntroy.dormdrop.domain.Merchantapply;
import com.baomidou.mybatisplus.extension.service.IService;
import com.juntroy.dormdrop.request.AdminMerchantapplyListRequest;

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

    Page<Merchantapply> adminList(AdminMerchantapplyListRequest request);

    List<Merchantapply> adminListAll(AdminMerchantapplyListRequest request);

    Boolean pass(Integer id);

    Boolean reject(Integer id);
}
