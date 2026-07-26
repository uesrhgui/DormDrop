package com.juntroy.dormdrop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName merchantApply
 */
@TableName(value ="merchantApply")
@Data
public class Merchantapply {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 申请时间
     */
    private Date applyTime;

    /**
     * 处理时间
     */
    private Date handleTime;

    /**
     * 处理状态
     */
    private String status;
}