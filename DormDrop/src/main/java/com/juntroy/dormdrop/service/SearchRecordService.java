package com.juntroy.dormdrop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.juntroy.dormdrop.domain.SearchRecord;

import java.util.List;

/**
 * @author juntroy
 * @description 针对表【searchRecord】的数据库操作Service
 */
public interface SearchRecordService extends IService<SearchRecord> {

    void addSearchRecord(Long userId, String keyword, Integer goodsClass);

    List<SearchRecord> listByUserId(Long userId);
}
