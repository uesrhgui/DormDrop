package com.juntroy.dormdrop.service;

import com.juntroy.dormdrop.domain.Goodsapply;
import com.baomidou.mybatisplus.extension.service.IService;
import com.juntroy.dormdrop.request.GoodsAddRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
* @author juntroy
* @description 针对表【goodsApply】的数据库操作Service
* @createDate 2025-11-15 15:16:20
*/
public interface GoodsapplyService extends IService<Goodsapply> {

    Boolean addGoods(Long id, GoodsAddRequest goodsAddRequest);

    Boolean addGoodsImg(Long id, MultipartFile file);

    List<Goodsapply> searchGoodsByUserId(Long userId, String status);

    Boolean cancel(Integer id, Long userId);
}
