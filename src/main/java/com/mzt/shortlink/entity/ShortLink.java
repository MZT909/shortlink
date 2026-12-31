package com.mzt.shortlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 短链接实体
 */
@Data
@TableName("short_link")
public class ShortLink {

    /** 主键由号段模式生成 */
    @TableId(type = IdType.INPUT)
    private Long id;

    private String shortCode;

    private String originalUrl;

    private LocalDateTime createTime;
}
