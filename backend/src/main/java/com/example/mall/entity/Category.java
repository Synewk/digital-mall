package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("category")
public class Category {

    @TableId(type = IdType.AUTO)
    private Long categoryId;

    /** 父分类编号，0 表示一级分类 */
    private Long parentId;

    private String name;

    private Integer sort;

    /** 1 启用 0 停用 */
    private Integer status;
}
