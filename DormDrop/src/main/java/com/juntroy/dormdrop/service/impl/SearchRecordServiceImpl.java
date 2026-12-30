package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juntroy.dormdrop.domain.SearchRecord;
import com.juntroy.dormdrop.mapper.SearchRecordMapper;
import com.juntroy.dormdrop.service.SearchRecordService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author juntroy
 * @description 针对表【searchRecord】的数据库操作Service实现
 */
@Service
public class SearchRecordServiceImpl extends ServiceImpl<SearchRecordMapper, SearchRecord>
        implements SearchRecordService {

    private static final int MAX_KEYWORD_LENGTH = 100;

    @Override
    public void addSearchRecord(Long userId, String keyword, Integer goodsClass) {
        if (userId == null || StringUtils.isBlank(keyword)) {
            return;
        }
        String trimmedKeyword = keyword.trim();
        if (trimmedKeyword.length() > MAX_KEYWORD_LENGTH) {
            trimmedKeyword = trimmedKeyword.substring(0, MAX_KEYWORD_LENGTH);
        }
        SearchRecord searchRecord = new SearchRecord();
        searchRecord.setUserId(userId);
        searchRecord.setKeyword(trimmedKeyword);
        searchRecord.setGoodsClass(goodsClass);
        searchRecord.setCreateTime(new Date());
        this.save(searchRecord);
    }

    @Override
    public List<SearchRecord> listByUserId(Long userId) {
        QueryWrapper<SearchRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId);
        queryWrapper.orderByDesc("createTime");
        return this.list(queryWrapper);
    }
}
