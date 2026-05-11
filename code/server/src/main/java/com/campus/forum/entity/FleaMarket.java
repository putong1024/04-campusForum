package com.campus.forum.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.forum.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 跳蚤市场实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("flea_market")
public class FleaMarket extends BaseEntity {
    @TableField("user_id")
    private Long userId;
    @TableField("item_name")
    private String itemName;
    private String description;
    private BigDecimal price;
    private String images; // JSON格式
    private String contact;
    private Integer status; // 1-上架，2-下架，3-删除
}
