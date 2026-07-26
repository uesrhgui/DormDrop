package com.juntroy.dormdrop.common;

import lombok.Data;

import java.io.Serializable;

/**
 * @author JunTroy
 * @email 1437743263@qq.com
 */
@Data
public class PageRequest implements Serializable {
    private static final long serialVersionUID = -57833389349328605L;
    private int pageNum = 1;
    private int pageSize = 6;
}
