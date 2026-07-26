package com.juntroy.dormdrop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.juntroy.dormdrop.domain.Students;
import com.juntroy.dormdrop.mapper.StudentsMapper;
import com.juntroy.dormdrop.service.StudentsService;
import org.springframework.stereotype.Service;

/**
* @author juntroy
* @description 针对表【students】的数据库操作Service实现
* @createDate 2025-11-04 19:59:35
*/
@Service
public class StudentsServiceImpl extends ServiceImpl<StudentsMapper, Students>
    implements StudentsService {

}




